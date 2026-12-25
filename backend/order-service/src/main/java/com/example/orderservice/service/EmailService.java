package com.example.orderservice.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Async
    public void sendConfirmation(String recipient) {
        sendConfirmationSynchronously(recipient);
    }

    public void sendConfirmationSynchronously(String recipient) {
        System.out.println("Bắt đầu mô phỏng gửi email tới " + recipient + " trên " + Thread.currentThread().getName());
        try {
            Thread.sleep(5000);
            System.out.println("Gửi email mô phỏng thành công tới " + recipient);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
