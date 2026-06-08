package com.nhom1.miniecommerce.dto;

import com.nhom1.miniecommerce.domain.Order;
import com.nhom1.miniecommerce.domain.OrderStatus;
import com.nhom1.miniecommerce.domain.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        String id,
        String buyerId,
        String buyerName,
        String sellerId,
        String sellerName,
        String productId,
        String productName,
        BigDecimal originalPrice,
        BigDecimal importTax,
        BigDecimal commissionFee,
        BigDecimal bnplFee,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        int deliveryDays,
        boolean isFraud,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getBuyerId(),
                order.getBuyerName(),
                order.getSellerId(),
                order.getSellerName(),
                order.getProductId(),
                order.getProductName(),
                order.getOriginalPrice(),
                order.getImportTax(),
                order.getCommissionFee(),
                order.getBnplFee(),
                order.getShippingFee(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getDeliveryDays(),
                order.isFraud(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
