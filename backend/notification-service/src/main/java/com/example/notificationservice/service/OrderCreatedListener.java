package com.example.notificationservice.service;

import com.example.notificationservice.config.MessagingConfig;
import com.example.notificationservice.dto.OrderCreatedMessage;
import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import java.nio.charset.StandardCharsets;

@Service
public class OrderCreatedListener {
    private final NotificationRepository repository;
    private final ObjectMapper objectMapper;

    public OrderCreatedListener(NotificationRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = MessagingConfig.QUEUE)
    @Transactional
    public void receive(Message message) {
        OrderCreatedMessage event;
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8).trim();
            // Đọc cả message dạng ID đã được gửi trước khi chuyển sang JSON.
            event = body.matches("[0-9]+")
                    ? new OrderCreatedMessage(Long.valueOf(body), "ORDER_CREATED")
                    : objectMapper.readValue(body, OrderCreatedMessage.class);
            if (event == null || event.orderId() == null || event.orderId() <= 0
                    || !"ORDER_CREATED".equals(event.eventType())) {
                throw new IllegalArgumentException("Sự kiện tạo đơn hàng không hợp lệ");
            }
        } catch (RuntimeException ex) {
            throw new AmqpRejectAndDontRequeueException("Message tạo đơn hàng không hợp lệ", ex);
        }
        Long orderId = event.orderId();
        // Một đơn chỉ có một thông báo dù RabbitMQ chuyển lại message.
        if (!repository.existsById(orderId)) {
            repository.save(new Notification(orderId));
        }
    }
}
