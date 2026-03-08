package com.example.inventoryservice.kafka;

import com.example.common.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InventoryDLTConsumer {

    @KafkaListener(topics = "order-created.DLT")
    public void consumeDLT(OrderCreatedEvent event) {

        log.error("Message moved to DLT for orderId {}", event.getOrderId());
    }
}
