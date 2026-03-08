package com.example.paymentservice.consumer;

import com.example.paymentservice.service.PaymentService;
import com.example.common.event.InventoryReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final PaymentService paymentService;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(topics = "inventory-reserved", groupId = "payment-group")
    public void consume(InventoryReservedEvent event,
                        Acknowledgment acknowledgment) {

        log.info("Received inventory-reserved for orderId: {}", event.getOrderId());

        paymentService.processPayment(event);

        acknowledgment.acknowledge();
    }

    @KafkaListener(topics = "inventory-reserved.DLT", groupId = "payment-dlt-group")
    public void handleDlt(InventoryReservedEvent event) {

        log.error("Message sent to DLT for orderId: {}", event.getOrderId());
    }
}