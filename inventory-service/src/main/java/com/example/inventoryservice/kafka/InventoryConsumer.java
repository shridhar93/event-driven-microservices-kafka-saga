package com.example.inventoryservice.kafka;

import com.example.common.event.OrderCreatedEvent;
import com.example.common.event.InventoryReservedEvent;
import com.example.common.event.InventoryFailedEvent;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.entity.InventoryReservation;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.repository.InventoryReservationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryProducer inventoryProducer;

    @RetryableTopic(
            attempts = "3",
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(topics = "order-created", groupId = "inventory-group")
    public void consume(OrderCreatedEvent event) {

        log.info("Inventory received order: {}", event.getOrderId());

        // 1️⃣ Check if reservation already exists (Idempotency)
        if (reservationRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.info("Reservation already exists for orderId {}", event.getOrderId());
            return;
        }

        Inventory inventory =
                inventoryRepository.findByProductId(event.getProductId())
                        .orElse(null);

        log.info(
                "Stock available: {}, requested: {}",
                inventory != null ? inventory.getQuantity() : "NULL",
                event.getQuantity()
        );

        if (inventory != null && inventory.getQuantity() >= event.getQuantity()) {

            // Deduct inventory
            inventory.setQuantity(
                    inventory.getQuantity() - event.getQuantity()
            );

            inventoryRepository.save(inventory);

            // 2️⃣ Save reservation record
            InventoryReservation reservation =
                    new InventoryReservation(
                            null,
                            event.getOrderId(),
                            event.getProductId(),
                            event.getQuantity(),
                            "RESERVED"
                    );

            reservationRepository.save(reservation);

            InventoryReservedEvent reservedEvent =
                    new InventoryReservedEvent(
                            event.getOrderId(),
                            event.getProductId(),
                            event.getProductName(),
                            event.getPrice(),
                            event.getQuantity()
                    );

            inventoryProducer.sendInventoryReservedEvent(reservedEvent);

            log.info("Inventory reserved for orderId: {}", event.getOrderId());

        } else {

            InventoryFailedEvent failedEvent =
                    new InventoryFailedEvent(
                            event.getOrderId(),
                            event.getProductId()
                    );

            inventoryProducer.sendInventoryFailedEvent(failedEvent);

            log.info("Inventory failed for orderId: {}", event.getOrderId());
        }
    }
}