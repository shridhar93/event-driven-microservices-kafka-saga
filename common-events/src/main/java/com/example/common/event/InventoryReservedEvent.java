package com.example.common.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryReservedEvent {

    private Long orderId;
    private Long productId;
    private String productName;
    private Double price;
    private Integer quantity;
}
