package com.nhom1.miniecommerce.controller;

import com.nhom1.miniecommerce.dto.BuyNowRequest;
import com.nhom1.miniecommerce.dto.OrderResponse;
import com.nhom1.miniecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/buy-now")
    public OrderResponse buyNow(@AuthenticationPrincipal UserDetails userDetails,
                                @Valid @RequestBody BuyNowRequest request) {
        return orderService.buyNow(userDetails.getUsername(), request);
    }
}
