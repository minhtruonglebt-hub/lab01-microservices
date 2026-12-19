package com.example.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {
    public static final String QUEUE = "notifications.order-created";

    @Bean
    public Declarables orderEvents() {
        DirectExchange exchange = new DirectExchange("orders.events", true, false);
        Queue queue = QueueBuilder.durable(QUEUE).build();
        return new Declarables(exchange, queue, BindingBuilder.bind(queue).to(exchange).with("order.created"));
    }
}
