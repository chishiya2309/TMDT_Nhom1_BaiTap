package com.nhom1.miniecommerce.dto;

import com.nhom1.miniecommerce.domain.AppUser;
import com.nhom1.miniecommerce.domain.Role;
import java.math.BigDecimal;

public record UserResponse(
        String id,
        String username,
        String name,
        int accountAgeDays,
        BigDecimal bnplLimit,
        boolean hasShippingSubscription,
        Role role
) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getAccountAgeDays(),
                user.getBnplLimit(),
                user.isHasShippingSubscription(),
                user.getRole()
        );
    }
}
