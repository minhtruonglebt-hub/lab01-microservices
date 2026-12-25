package com.example.orderservice.controller;

import com.example.orderservice.service.EmailService;
import com.example.orderservice.config.OrderMessagingConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {
    private final EmailService emailService;
    private final RabbitTemplate rabbit;

    public AsyncDemoController(EmailService emailService, RabbitTemplate rabbit) {
        this.emailService = emailService;
        this.rabbit = rabbit;
    }

    @PostMapping("/order/sync")
    public String createOrderSync() throws InterruptedException {
        Thread.sleep(1000);
        emailService.sendConfirmationSynchronously("khách hàng mẫu");
        return "Đặt hàng mô phỏng thành công";
    }

    @PostMapping("/order/message")
    public String createOrderMessage() throws InterruptedException {
        Thread.sleep(1000);
        rabbit.convertAndSend(OrderMessagingConfig.EMAIL_DEMO_QUEUE, "Gửi email xác nhận đơn hàng");
        return "Đã gửi message mô phỏng";
    }

    @PostMapping("/order")
    public String createOrder() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng; Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng mô phỏng thành công");
        emailService.sendConfirmation("khách hàng mẫu");
        return "Đặt hàng mô phỏng thành công; email đang xử lý nền";
    }
}
