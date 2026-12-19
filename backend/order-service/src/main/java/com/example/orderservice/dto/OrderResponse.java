package com.example.orderservice.dto;
import com.example.orderservice.entity.OrderStatus; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.List;
public record OrderResponse(Long id, Long customerId, String customerName, String customerPhone, String shippingAddress, OrderStatus status, BigDecimal totalAmount, LocalDateTime createdAt, List<OrderItemResponse> items) {}
