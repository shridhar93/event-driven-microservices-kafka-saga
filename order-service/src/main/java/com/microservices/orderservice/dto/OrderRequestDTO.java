package com.microservices.orderservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Data
public class OrderRequestDTO {

    @NotNull
    private Long productId;
    @NotNull
    private String productName;

    private Double price;

    @NotNull
    @Min(1)
    private Integer quantity;
}
