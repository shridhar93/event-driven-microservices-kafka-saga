package com.microservices.orderservice.consumer;

import com.example.common.event.InventoryFailedEvent;
import com.example.common.event.PaymentCompletedEvent;
import com.example.common.event.PaymentFailedEvent;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-completed", groupId = "order-group")
    public void handlePaymentCompleted(PaymentCompletedEvent event) {

        log.info("Payment completed for orderId: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);

        if (order != null) {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "order-group")
    public void handlePaymentFailed(PaymentFailedEvent event) {

        log.info("Payment failed for orderId: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);

        if (order != null) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }

    @KafkaListener(topics = "inventory-failed", groupId = "order-group")
    public void handleInventoryFailed(InventoryFailedEvent event) {

        log.info("Inventory failed for orderId: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);

        if (order != null) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }

}
