package com.example.orderservice.service;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.entity.CartItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository repository;

    public CartService(CartRepository repository) {
        this.repository = repository;
    }

    /** Lấy giỏ hàng của khách, chưa có thì tạo mới. */
    @Transactional
    public Cart getOrCreate(Long customerId) {
        return repository.findByCustomerId(customerId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setCustomerId(customerId);
            return repository.save(cart);
        });
    }

    @Transactional
    public Cart addItem(Long customerId, CartItem data) {
        Cart cart = getOrCreate(customerId);
        // Đã có sản phẩm trong giỏ -> cộng dồn số lượng
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(data.getProductId()))
                .findFirst().orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + data.getQuantity());
            existing.setUnitPrice(data.getUnitPrice());
        } else {
            data.setId(null);
            data.setCart(cart);
            cart.getItems().add(data);
        }
        return repository.save(cart);
    }

    @Transactional
    public Cart updateQuantity(Long customerId, Long itemId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Số lượng phải >= 1");
        }
        Cart cart = getOrCreate(customerId);
        findItem(cart, itemId).setQuantity(quantity);
        return repository.save(cart);
    }

    @Transactional
    public Cart removeItem(Long customerId, Long itemId) {
        Cart cart = getOrCreate(customerId);
        cart.getItems().remove(findItem(cart, itemId));
        return repository.save(cart);
    }

    @Transactional
    public void clear(Long customerId) {
        Cart cart = getOrCreate(customerId);
        cart.getItems().clear();
        repository.save(cart);
    }

    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mục giỏ hàng id=" + itemId));
    }
}
