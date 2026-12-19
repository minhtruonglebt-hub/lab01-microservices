package com.example.notificationservice.service;

import com.example.notificationservice.config.MessagingConfig;
import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderCreatedListener {
    private final NotificationRepository repository;

    public OrderCreatedListener(NotificationRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = MessagingConfig.QUEUE)
    @Transactional
    public void receive(String orderIdText) {
        Long orderId = Long.valueOf(orderIdText);
        // Một đơn chỉ có một thông báo dù RabbitMQ chuyển lại message.
        if (!repository.existsById(orderId)) {
            repository.save(new Notification(orderId));
        }
    }
}
