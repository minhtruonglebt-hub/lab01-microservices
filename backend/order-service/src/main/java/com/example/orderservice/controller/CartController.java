package com.example.orderservice.controller;

import com.example.orderservice.dto.CartItemRequest;
import com.example.orderservice.dto.CartQuantityRequest;
import com.example.orderservice.dto.CartResponse;
import com.example.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts/customer/{customerId}")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public CartResponse getCart(@PathVariable Long customerId) {
        return CartResponse.from(service.getOrCreate(customerId));
    }

    @PostMapping("/items")
    public CartResponse addItem(@PathVariable Long customerId, @Valid @RequestBody CartItemRequest item) {
        return CartResponse.from(service.addItem(customerId, item.toEntity()));
    }

    // body: {"quantity": 3}
    @PutMapping("/items/{itemId}")
    public CartResponse updateQuantity(@PathVariable Long customerId, @PathVariable Long itemId,
                               @Valid @RequestBody CartQuantityRequest body) {
        return CartResponse.from(service.updateQuantity(customerId, itemId, body.quantity()));
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(@PathVariable Long customerId, @PathVariable Long itemId) {
        return CartResponse.from(service.removeItem(customerId, itemId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@PathVariable Long customerId) {
        service.clear(customerId);
        return ResponseEntity.noContent().build();
    }
}
