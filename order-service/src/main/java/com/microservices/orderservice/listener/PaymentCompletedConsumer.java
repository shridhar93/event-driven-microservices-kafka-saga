package com.microservices.orderservice.listener;

import com.example.common.event.PaymentCompletedEvent;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;



@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentCompletedConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(
            topics = "payment-completed",
            groupId = "order-group"
    )
    public void consume(PaymentCompletedEvent event) {

        log.info("Received PaymentCompletedEvent: {}", event);

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("SUCCESS".equals(event.getStatus())) {
            order.setStatus(OrderStatus.COMPLETED);
        } else if ("FAILED".equals(event.getStatus())) {
            order.setStatus(OrderStatus.CANCELLED);
        }

        orderRepository.save(order);

        log.info("Order status updated to {}", order.getStatus());
    }

}
