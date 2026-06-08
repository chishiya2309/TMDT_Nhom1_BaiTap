package com.nhom1.miniecommerce.service;

import com.nhom1.miniecommerce.domain.Order;
import com.nhom1.miniecommerce.domain.OrderStatus;
import com.nhom1.miniecommerce.dto.DashboardResponse;
import com.nhom1.miniecommerce.dto.OrderResponse;
import com.nhom1.miniecommerce.exception.ApiException;
import com.nhom1.miniecommerce.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final OrderRepository orderRepository;

    public AdminService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public DashboardResponse dashboard() {
        BigDecimal totalCommission = BigDecimal.ZERO;
        BigDecimal totalBnplFees = BigDecimal.ZERO;

        for (Order order : orderRepository.findAll()) {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                totalCommission = totalCommission.add(order.getCommissionFee());
                totalBnplFees = totalBnplFees.add(order.getBnplFee());
            }
        }

        return new DashboardResponse(totalCommission, totalBnplFees, orderRepository.countByFraudTrue());
    }

    public List<OrderResponse> pendingFraudOrders() {
        return orderRepository.findByFraudTrueAndStatus(OrderStatus.PENDING_REVIEW).stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse approve(String orderId) {
        Order order = findOrder(orderId);
        order.setStatus(OrderStatus.APPROVED);
        return OrderResponse.from(orderRepository.save(order));
    }

    public OrderResponse cancel(String orderId) {
        Order order = findOrder(orderId);
        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    private Order findOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    }
}
