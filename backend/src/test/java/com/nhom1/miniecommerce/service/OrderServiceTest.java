package com.nhom1.miniecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhom1.miniecommerce.domain.AppUser;
import com.nhom1.miniecommerce.domain.Order;
import com.nhom1.miniecommerce.domain.OrderStatus;
import com.nhom1.miniecommerce.domain.PaymentMethod;
import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.ProductOrigin;
import com.nhom1.miniecommerce.domain.Role;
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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userRepository, productRepository, sellerRepository, orderRepository);
        lenient().when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void freemiumDomesticCodUsesFivePercentCommissionAndFlatShipping() {
        arrange(user("buyer", 30, false, "10000000"),
                product("p1", "s1", "1000000", ProductOrigin.DOMESTIC),
                seller("s1", StoreType.FREEMIUM));

        OrderResponse response = orderService.buyNow("buyer", new BuyNowRequest("p1", PaymentMethod.COD));

        assertEquals(new BigDecimal("50000"), response.commissionFee());
        assertEquals(new BigDecimal("30000"), response.shippingFee());
        assertEquals(BigDecimal.ZERO.setScale(0), response.importTax());
        assertEquals(BigDecimal.ZERO.setScale(0), response.bnplFee());
        assertEquals(new BigDecimal("1030000"), response.totalAmount());
        assertEquals(2, response.deliveryDays());
        assertFalse(response.isFraud());
        assertEquals(OrderStatus.APPROVED, response.status());
    }

    @Test
    void premiumInternationalBnplAddsImportTaxDeliveryDaysAndThreePercentBnplFee() {
        arrange(user("buyer", 30, false, "10000000"),
                product("p1", "s1", "1000000", ProductOrigin.INTERNATIONAL),
                seller("s1", StoreType.PREMIUM));

        OrderResponse response = orderService.buyNow("buyer", new BuyNowRequest("p1", PaymentMethod.BNPL));

        assertEquals(new BigDecimal("20000"), response.commissionFee());
        assertEquals(new BigDecimal("100000"), response.importTax());
        assertEquals(new BigDecimal("33900"), response.bnplFee());
        assertEquals(new BigDecimal("1163900"), response.totalAmount());
        assertEquals(10, response.deliveryDays());
    }

    @Test
    void subscriptionRemovesShippingAndNewAccountIsMarkedFraud() {
        arrange(user("buyer", 0, true, "10000000"),
                product("p1", "s1", "500000", ProductOrigin.DOMESTIC),
                seller("s1", StoreType.FREEMIUM));

        OrderResponse response = orderService.buyNow("buyer", new BuyNowRequest("p1", PaymentMethod.CARD));

        assertEquals(BigDecimal.ZERO.setScale(0), response.shippingFee());
        assertEquals(new BigDecimal("500000"), response.totalAmount());
        assertTrue(response.isFraud());
        assertEquals(OrderStatus.PENDING_REVIEW, response.status());
    }

    @Test
    void bnplOrderIsRejectedWhenTotalExceedsLimit() {
        arrange(user("buyer", 30, false, "100000"),
                product("p1", "s1", "1000000", ProductOrigin.DOMESTIC),
                seller("s1", StoreType.FREEMIUM));

        ApiException exception = assertThrows(ApiException.class,
                () -> orderService.buyNow("buyer", new BuyNowRequest("p1", PaymentMethod.BNPL)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        verify(orderRepository, never()).save(any(Order.class));
    }

    private void arrange(AppUser user, Product product, Seller seller) {
        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(sellerRepository.findById(seller.getId())).thenReturn(Optional.of(seller));
    }

    private AppUser user(String username, int accountAgeDays, boolean hasShippingSubscription, String bnplLimit) {
        AppUser user = new AppUser(username, "hash", "Test Buyer", accountAgeDays,
                new BigDecimal(bnplLimit), hasShippingSubscription, Role.BUYER);
        user.setId("u1");
        return user;
    }

    private Product product(String id, String sellerId, String price, ProductOrigin origin) {
        Product product = new Product("Test Product", new BigDecimal(price), sellerId, origin,
                "Fashion", "/assets/test.svg");
        product.setId(id);
        return product;
    }

    private Seller seller(String id, StoreType storeType) {
        Seller seller = new Seller("Test Seller", storeType);
        seller.setId(id);
        return seller;
    }
}
