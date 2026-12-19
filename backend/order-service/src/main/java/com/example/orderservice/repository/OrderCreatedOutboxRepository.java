package com.example.orderservice.repository;

import com.example.orderservice.entity.OrderCreatedOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderCreatedOutboxRepository extends JpaRepository<OrderCreatedOutbox, Long> {
    List<OrderCreatedOutbox> findTop50BySentFalseOrderByIdAsc();
}
