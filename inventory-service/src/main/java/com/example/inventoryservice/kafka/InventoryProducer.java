package com.example.inventoryservice.kafka;

import com.example.common.event.InventoryFailedEvent;
import com.example.common.event.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String INVENTORY_RESERVED_TOPIC = "inventory-reserved";
    private static final String INVENTORY_FAILED_TOPIC = "inventory-failed";

    public void sendInventoryReservedEvent(InventoryReservedEvent event) {

        kafkaTemplate.send(
                INVENTORY_RESERVED_TOPIC,
                String.valueOf(event.getOrderId()),
                event
        );
    }

    public void sendInventoryFailedEvent(InventoryFailedEvent event) {

        kafkaTemplate.send(
                INVENTORY_FAILED_TOPIC,
                String.valueOf(event.getOrderId()),
                event
        );
    }
}