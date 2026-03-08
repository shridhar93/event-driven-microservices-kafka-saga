package com.microservices.orderservice.service;


import com.example.common.event.OrderCreatedEvent;
import com.microservices.orderservice.dto.OrderRequestDTO;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

    }

    public Order createOrder(OrderRequestDTO request) {

        // Convert DTO → Entity
        Order order = new Order();

        order.setProductId(request.getProductId());
        order.setProductName(request.getProductName());
        order.setPrice(request.getPrice());
        order.setQuantity(request.getQuantity());

        // Initial saga state
        order.setStatus(OrderStatus.CREATED);

        // Persist order
        Order savedOrder = orderRepository.save(order);

        // Convert Entity → Event
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(savedOrder.getOrderId());
        event.setProductId(savedOrder.getProductId());
        event.setProductName(savedOrder.getProductName());
        event.setPrice(savedOrder.getPrice());
        event.setQuantity(savedOrder.getQuantity());

        // Publish Kafka event
        orderProducer.sendOrderEvent(event);

        return savedOrder;
    }
}
