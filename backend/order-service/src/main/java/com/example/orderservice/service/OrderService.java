package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    // Các trạng thái được phép chuyển tiếp
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.SHIPPING, OrderStatus.CANCELLED),
            OrderStatus.SHIPPING, Set.of(OrderStatus.COMPLETED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public List<Order> getAll(OrderStatus status, Long customerId) {
        if (status != null && customerId != null) {
            return repository.findByStatusAndCustomerIdOrderByCreatedAtDesc(status, customerId);
        }
        if (status != null) {
            return repository.findByStatusOrderByCreatedAtDesc(status);
        }
        if (customerId != null) {
            return repository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        }
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng id=" + id));
    }

    @Transactional
    public Order create(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }
        order.setId(null);
        order.setStatus(OrderStatus.PENDING);
        prepareItems(order);
        return repository.save(order);
    }

    /** Chỉ sửa được khi đơn còn ở trạng thái PENDING. */
    @Transactional
    public Order update(Long id, Order data) {
        Order order = getById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Chỉ được sửa đơn hàng ở trạng thái PENDING");
        }
        if (data.getItems() == null || data.getItems().isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }
        order.setCustomerId(data.getCustomerId());
        order.setCustomerName(data.getCustomerName());
        order.setCustomerPhone(data.getCustomerPhone());
        order.setShippingAddress(data.getShippingAddress());

        order.getItems().clear();               // orphanRemoval xóa chi tiết cũ
        order.getItems().addAll(data.getItems());
        prepareItems(order);
        return repository.save(order);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = getById(id);
        if (!TRANSITIONS.get(order.getStatus()).contains(newStatus)) {
            throw new IllegalStateException(
                    "Không thể chuyển trạng thái từ " + order.getStatus() + " sang " + newStatus);
        }
        order.setStatus(newStatus);
        return repository.save(order);
    }

    public void delete(Long id) {
        Order order = getById(id);
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CANCELLED) {
            throw new IllegalStateException("Chỉ xóa được đơn PENDING hoặc CANCELLED");
        }
        repository.delete(order);
    }

    /** Gắn order cho từng item, tính thành tiền và tổng tiền ở phía server. */
    private void prepareItems(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            item.setId(null);
            item.setOrder(order);
            item.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            total = total.add(item.getSubtotal());
        }
        order.setTotalAmount(total);
    }
}
