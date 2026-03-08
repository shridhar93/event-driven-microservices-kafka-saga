package com.microservices.orderservice.listener;

import com.example.common.event.PaymentFailedEvent;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "payment-events", groupId = "order-group")
    public void handlePaymentFailed(PaymentFailedEvent event) {

        Order order = orderRepository
                .findById(event.getOrderId())
                .orElseThrow();

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        System.out.println("Order cancelled for orderId: " + event.getOrderId());
    }
}
