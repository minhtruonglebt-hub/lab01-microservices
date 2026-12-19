package com.example.orderservice.dto;

import com.example.orderservice.entity.CartItem;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CartItemRequest(
        @NotNull @Positive Long productId,
        @NotBlank @Size(max = 200) String productName,
        @NotNull @DecimalMin("0.0") BigDecimal unitPrice,
        @NotNull @Min(1) Integer quantity) {
    public CartItem toEntity() {
        CartItem item = new CartItem();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setUnitPrice(unitPrice);
        item.setQuantity(quantity);
        return item;
    }
}
