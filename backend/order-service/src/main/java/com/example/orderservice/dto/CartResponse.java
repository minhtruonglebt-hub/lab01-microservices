package com.example.orderservice.dto;

import com.example.orderservice.entity.Cart;
import java.math.BigDecimal;
import java.util.List;

public record CartResponse(Long id, Long customerId, List<CartItemResponse> items, BigDecimal totalAmount) {
    public record CartItemResponse(Long id, Long productId, String productName, BigDecimal unitPrice, Integer quantity) {}

    public static CartResponse from(Cart cart) {
        var items = cart.getItems().stream().map(item -> new CartItemResponse(
                item.getId(), item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity())).toList();
        return new CartResponse(cart.getId(), cart.getCustomerId(), items, cart.getTotalAmount());
    }
}
