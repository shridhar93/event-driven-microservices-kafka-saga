package com.example.common.event;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCompletedEvent {

    private Long orderId;
    private Long productId;
    private Integer quantity;
    private String paymentId;
    private String status;
    private String message;
}
