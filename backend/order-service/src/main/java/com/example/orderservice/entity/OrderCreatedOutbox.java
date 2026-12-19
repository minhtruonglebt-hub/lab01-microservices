package com.example.orderservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_created_outbox")
public class OrderCreatedOutbox {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private Long orderId;
    @Column(nullable = false)
    private boolean sent;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected OrderCreatedOutbox() {}

    public OrderCreatedOutbox(Long orderId) {
        this.orderId = orderId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getOrderId() { return orderId; }
    public void markSent() { sent = true; }
}
