package com.nhom1.miniecommerce.service;

import com.nhom1.miniecommerce.domain.AppUser;
import com.nhom1.miniecommerce.domain.Order;
import com.nhom1.miniecommerce.domain.OrderStatus;
import com.nhom1.miniecommerce.domain.PaymentMethod;
import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.ProductOrigin;
import com.nhom1.miniecommerce.domain.Seller;
import com.nhom1.miniecommerce.domain.StoreType;
import com.nhom1.miniecommerce.dto.BuyNowRequest;
import com.nhom1.miniecommerce.dto.OrderResponse;
import com.nhom1.miniecommerce.exception.ApiException;
import com.nhom1.miniecommerce.repository.OrderRepository;
import com.nhom1.miniecommerce.repository.ProductRepository;
import com.nhom1.miniecommerce.repository.SellerRepository;
import com.nhom1.miniecommerce.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(0, RoundingMode.HALF_UP);
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("30000");
    private static final BigDecimal IMPORT_TAX_RATE = new BigDecimal("0.10");
    private static final BigDecimal BNPL_FEE_RATE = new BigDecimal("0.03");
    private static final BigDecimal FREEMIUM_COMMISSION_RATE = new BigDecimal("0.05");
    private static final BigDecimal PREMIUM_COMMISSION_RATE = new BigDecimal("0.02");

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, ProductRepository productRepository,
                        SellerRepository sellerRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
        this.orderRepository = orderRepository;
    }

    public OrderResponse buyNow(String username, BuyNowRequest request) {
        AppUser buyer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        Seller seller = sellerRepository.findById(product.getSellerId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Seller not found"));

        BigDecimal originalPrice = money(product.getPrice());
        BigDecimal importTax = product.getOrigin() == ProductOrigin.INTERNATIONAL
                ? percentage(originalPrice, IMPORT_TAX_RATE)
                : ZERO;
        BigDecimal commission = percentage(originalPrice, commissionRate(seller.getStoreType()));
        BigDecimal shippingFee = buyer.isHasShippingSubscription() ? ZERO : SHIPPING_FEE;
        int deliveryDays = product.getOrigin() == ProductOrigin.INTERNATIONAL ? 10 : 2;

        BigDecimal subtotal = originalPrice.add(importTax).add(shippingFee);
        BigDecimal bnplFee = request.paymentMethod() == PaymentMethod.BNPL
                ? percentage(subtotal, BNPL_FEE_RATE)
                : ZERO;
        BigDecimal total = money(subtotal.add(bnplFee));

        if (request.paymentMethod() == PaymentMethod.BNPL && total.compareTo(buyer.getBnplLimit()) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "BNPL limit exceeded. Total amount is " + total + " but limit is " + buyer.getBnplLimit());
        }

        boolean fraud = buyer.getAccountAgeDays() < 1;
        Order order = new Order();
        order.setBuyerId(buyer.getId());
        order.setBuyerName(buyer.getName());
        order.setSellerId(seller.getId());
        order.setSellerName(seller.getName());
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setOriginalPrice(originalPrice);
        order.setImportTax(importTax);
        order.setCommissionFee(commission);
        order.setBnplFee(bnplFee);
        order.setShippingFee(shippingFee);
        order.setTotalAmount(total);
        order.setPaymentMethod(request.paymentMethod());
        order.setDeliveryDays(deliveryDays);
        order.setFraud(fraud);
        order.setStatus(fraud ? OrderStatus.PENDING_REVIEW : OrderStatus.APPROVED);
        order.setCreatedAt(Instant.now());

        return OrderResponse.from(orderRepository.save(order));
    }

    private BigDecimal commissionRate(StoreType storeType) {
        return storeType == StoreType.PREMIUM ? PREMIUM_COMMISSION_RATE : FREEMIUM_COMMISSION_RATE;
    }

    private BigDecimal percentage(BigDecimal value, BigDecimal rate) {
        return money(value.multiply(rate));
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(0, RoundingMode.HALF_UP);
    }
}
