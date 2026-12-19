package com.example.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
        @Positive Long customerId,
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Size(max = 20) String customerPhone,
        @NotBlank @Size(max = 255) String shippingAddress,
        @NotEmpty List<@NotNull @Valid OrderItemRequest> items
) {}
