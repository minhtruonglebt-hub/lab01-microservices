package com.example.orderservice.messaging;

import com.example.orderservice.config.OrderMessagingConfig;
import com.example.orderservice.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailDemoConsumer {
    private final EmailService emailService;

    public EmailDemoConsumer(EmailService emailService) { this.emailService = emailService; }

    @RabbitListener(queues = OrderMessagingConfig.EMAIL_DEMO_QUEUE)
    public void receive(String message) {
        System.out.println("Nhận message Lab 04: " + message + " trên " + Thread.currentThread().getName());
        emailService.sendConfirmationSynchronously(message);
    }
}
