package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.entity.OrderCreatedOutbox;
import com.example.orderservice.repository.OrderCreatedOutboxRepository;
import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.*;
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
    private final ProductClient productClient;
    private final OrderCreatedOutboxRepository outbox;

    public OrderService(OrderRepository repository, ProductClient productClient, OrderCreatedOutboxRepository outbox) {
        this.repository = repository;
        this.productClient = productClient;
        this.outbox = outbox;
    }

    public List<OrderResponse> getAll(OrderStatus status, Long customerId) {
        List<Order> rows;
        if (status != null && customerId != null) {
            rows = repository.findByStatusAndCustomerIdOrderByCreatedAtDesc(status, customerId);
        } else if (status != null) rows = repository.findByStatusOrderByCreatedAtDesc(status);
        else if (customerId != null) rows = repository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        else rows = repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return rows.stream().map(this::toResponse).toList();
    }

    public OrderResponse getById(Long id) { return toResponse(entity(id)); }
    public ProductResponse getProduct(Long id) { return productClient.getProduct(id); }

    @Transactional
    public OrderResponse create(OrderRequest request) {
        Order order = new Order(); applyCustomer(order, request); order.setStatus(OrderStatus.PENDING);
        prepareItems(order, request.items());
        Order saved = repository.save(order);
        outbox.save(new OrderCreatedOutbox(saved.getId()));
        return toResponse(saved);
    }

    /** Chỉ sửa được khi đơn còn ở trạng thái PENDING. */
    @Transactional
    public OrderResponse update(Long id, OrderRequest data) {
        Order order = entity(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Chỉ được sửa đơn hàng ở trạng thái PENDING");
        }
        applyCustomer(order, data);
        order.getItems().clear();               // orphanRemoval xóa chi tiết cũ
        prepareItems(order, data.items());
        return toResponse(repository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = entity(id);
        if (!TRANSITIONS.get(order.getStatus()).contains(newStatus)) {
            throw new IllegalStateException(
                    "Không thể chuyển trạng thái từ " + order.getStatus() + " sang " + newStatus);
        }
        order.setStatus(newStatus);
        return toResponse(repository.save(order));
    }

    public void delete(Long id) {
        Order order = entity(id);
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CANCELLED) {
            throw new IllegalStateException("Chỉ xóa được đơn PENDING hoặc CANCELLED");
        }
        repository.delete(order);
    }

    private Order entity(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng id=" + id)); }
    private void applyCustomer(Order o, OrderRequest r) { o.setCustomerId(r.customerId()); o.setCustomerName(r.customerName()); o.setCustomerPhone(r.customerPhone()); o.setShippingAddress(r.shippingAddress()); }
    private void prepareItems(Order order, List<OrderItemRequest> requests) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest request : requests) {
            var product = productClient.getProduct(request.productId());
            if (!Boolean.TRUE.equals(product.active())) throw new IllegalStateException("Sản phẩm đã ngừng bán: " + product.name());
            if (product.quantity() == null || product.quantity() < request.quantity()) throw new IllegalStateException("Sản phẩm không đủ tồn kho: " + product.name());
            OrderItem item = new OrderItem(); item.setOrder(order); item.setProductId(product.id()); item.setProductName(product.name()); item.setUnitPrice(product.price()); item.setQuantity(request.quantity());
            item.setSubtotal(product.price().multiply(BigDecimal.valueOf(request.quantity()))); order.getItems().add(item); total = total.add(item.getSubtotal());
        }
        order.setTotalAmount(total);
    }
    private OrderResponse toResponse(Order o) { return new OrderResponse(o.getId(), o.getCustomerId(), o.getCustomerName(), o.getCustomerPhone(), o.getShippingAddress(), o.getStatus(), o.getTotalAmount(), o.getCreatedAt(), o.getItems().stream().map(i -> new OrderItemResponse(i.getId(), i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal())).toList()); }
}
