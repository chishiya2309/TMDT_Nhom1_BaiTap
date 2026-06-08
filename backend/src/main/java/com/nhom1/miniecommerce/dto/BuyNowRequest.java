package com.nhom1.miniecommerce.dto;

import com.nhom1.miniecommerce.domain.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BuyNowRequest(
        @NotBlank String productId,
        @NotNull PaymentMethod paymentMethod
) {
}
