package com.nhom1.miniecommerce.controller;

import com.nhom1.miniecommerce.dto.DashboardResponse;
import com.nhom1.miniecommerce.dto.OrderResponse;
import com.nhom1.miniecommerce.service.AdminService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/orders/fraud")
    public List<OrderResponse> fraudOrders() {
        return adminService.pendingFraudOrders();
    }

    @PatchMapping("/orders/{id}/approve")
    public OrderResponse approve(@PathVariable String id) {
        return adminService.approve(id);
    }

    @PatchMapping("/orders/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return adminService.cancel(id);
    }
}
