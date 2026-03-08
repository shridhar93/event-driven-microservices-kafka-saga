package com.example.inventoryservice.service;

import com.example.common.event.OrderCreatedEvent;
import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.entity.InventoryReservation;
import com.example.inventoryservice.repository.InventoryRepository;
import com.example.inventoryservice.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;

    @Transactional
    public void processOrder(OrderCreatedEvent event) {

        // Check if reservation already exists
        if (reservationRepository.findByOrderId(event.getOrderId()).isPresent()) {
            System.out.println("Reservation already exists for order: " + event.getOrderId());
            return;
        }

        Inventory inventory = inventoryRepository
                .findByProductId(event.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getQuantity() >= event.getQuantity()) {

            inventory.setQuantity(inventory.getQuantity() - event.getQuantity());
            inventoryRepository.save(inventory);

            InventoryReservation reservation =
                    new InventoryReservation(
                            null,
                            event.getOrderId(),
                            event.getProductId(),
                            event.getQuantity(),
                            "RESERVED"
                    );

            reservationRepository.save(reservation);

            System.out.println("Inventory reserved for order: " + event.getOrderId());

        } else {

            System.out.println("Inventory not available for order: " + event.getOrderId());
        }
    }
}