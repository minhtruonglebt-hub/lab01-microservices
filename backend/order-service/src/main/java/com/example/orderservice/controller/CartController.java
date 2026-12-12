package com.example.orderservice.controller;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.entity.CartItem;
import com.example.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/carts/customer/{customerId}")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public Cart getCart(@PathVariable Long customerId) {
        return service.getOrCreate(customerId);
    }

    @PostMapping("/items")
    public Cart addItem(@PathVariable Long customerId, @Valid @RequestBody CartItem item) {
        return service.addItem(customerId, item);
    }

    // body: {"quantity": 3}
    @PutMapping("/items/{itemId}")
    public Cart updateQuantity(@PathVariable Long customerId, @PathVariable Long itemId,
                               @RequestBody Map<String, Integer> body) {
        Integer quantity = body.get("quantity");
        if (quantity == null) {
            throw new IllegalArgumentException("Thiếu trường quantity");
        }
        return service.updateQuantity(customerId, itemId, quantity);
    }

    @DeleteMapping("/items/{itemId}")
    public Cart removeItem(@PathVariable Long customerId, @PathVariable Long itemId) {
        return service.removeItem(customerId, itemId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@PathVariable Long customerId) {
        service.clear(customerId);
        return ResponseEntity.noContent().build();
    }
}
