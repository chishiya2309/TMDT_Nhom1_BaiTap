package com.nhom1.miniecommerce.dto;

import java.math.BigDecimal;

public record DashboardResponse(
        BigDecimal totalCommission,
        BigDecimal totalBnplFees,
        long fraudOrderCount
) {
}
