package com.trackunit.cart.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddItemRequest(@NotBlank String productId, @NotNull @Positive Integer quantity) {
}
