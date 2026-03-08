package com.microservices.orderservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    private Long productId;
    private String productName;
    private Double price;
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}