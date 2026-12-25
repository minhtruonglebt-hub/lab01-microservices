package com.example.notificationservice.dto;

/** JSON event contract published by Order Service. */
public record OrderCreatedMessage(Long orderId, String eventType) {}
