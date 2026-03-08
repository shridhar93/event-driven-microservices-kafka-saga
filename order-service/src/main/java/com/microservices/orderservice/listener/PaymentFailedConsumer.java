package com.microservices.orderservice.listener;

import com.example.common.event.PaymentFailedEvent;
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
public class PaymentFailedConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(
            topics = "payment-failed",
            groupId = "order-group"
    )
    public void consume(PaymentFailedEvent event){

        log.info("Received PaymentFailedEvent: {}", event);

        Order order = orderRepository
                .findById(event.getOrderId())
                .orElseThrow();

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        log.info("Order status updated to CANCELLED for orderId: {}",
                event.getOrderId());
    }

}
