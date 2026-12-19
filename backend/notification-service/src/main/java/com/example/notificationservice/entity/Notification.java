package com.example.notificationservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    private Long orderId;
    @Column(nullable = false)
    private String message;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Notification() {}

    public Notification(Long orderId) {
        this.orderId = orderId;
        this.message = "Đã tiếp nhận đơn hàng #" + orderId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getOrderId() { return orderId; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
