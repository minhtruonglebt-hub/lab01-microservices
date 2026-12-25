package com.example.orderservice.service;

import com.example.orderservice.config.OrderMessagingConfig;
import com.example.orderservice.dto.OrderCreatedMessage;
import com.example.orderservice.repository.OrderCreatedOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OrderEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);
    private final OrderCreatedOutboxRepository repository;
    private final RabbitTemplate rabbit;
    private final ObjectMapper objectMapper;

    public OrderEventPublisher(OrderCreatedOutboxRepository repository, RabbitTemplate rabbit, ObjectMapper objectMapper) {
        this.repository = repository;
        this.rabbit = rabbit;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${app.messaging.publish-delay-ms:5000}")
    @Transactional
    public void publishPending() {
        for (var event : repository.findTop50BySentFalseOrderByIdAsc()) {
            try {
                MessageProperties properties = new MessageProperties();
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setContentEncoding(StandardCharsets.UTF_8.name());
                properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                properties.setMessageId("order-created-" + event.getOrderId());
                OrderCreatedMessage payload = new OrderCreatedMessage(event.getOrderId(), "ORDER_CREATED");
                Message message = new Message(objectMapper.writeValueAsBytes(payload), properties);
                CorrelationData correlation = new CorrelationData(UUID.randomUUID().toString());
                rabbit.send(OrderMessagingConfig.EXCHANGE, OrderMessagingConfig.ROUTING_KEY, message, correlation);
                var confirm = correlation.getFuture().get(5, TimeUnit.SECONDS);
                if (!confirm.isAck() || correlation.getReturned() != null) {
                    log.warn("RabbitMQ chưa nhận sự kiện đơn {}", event.getOrderId());
                    break;
                }
                event.markSent();
            } catch (Exception ex) {
                if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
                log.warn("Chưa gửi được sự kiện đơn {}. Sẽ thử lại.", event.getOrderId(), ex);
                break;
            }
        }
    }
}
