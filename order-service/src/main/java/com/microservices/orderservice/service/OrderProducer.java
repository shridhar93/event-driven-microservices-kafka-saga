package com.microservices.orderservice.service;

import com.example.common.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    private static final String ORDER_CREATED_TOPIC = "order-created";

    public void sendOrderEvent(OrderCreatedEvent event) {

        kafkaTemplate.send(
                ORDER_CREATED_TOPIC,
                String.valueOf(event.getOrderId()),
                event
        );

        System.out.println("OrderCreatedEvent sent: " + event);
    }
}