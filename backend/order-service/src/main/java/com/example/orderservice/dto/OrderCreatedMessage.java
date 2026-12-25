package com.example.orderservice.dto;

/** JSON event shared with Notification Service through RabbitMQ. */
public record OrderCreatedMessage(Long orderId, String eventType) {}
