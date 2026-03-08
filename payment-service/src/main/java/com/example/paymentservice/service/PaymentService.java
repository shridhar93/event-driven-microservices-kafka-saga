package com.example.paymentservice.service;

import com.example.common.event.InventoryReservedEvent;
import com.example.common.event.PaymentCompletedEvent;
import com.example.common.event.PaymentFailedEvent;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.topics.payment-completed}")
    private String paymentCompletedTopic;

    @Value("${app.topics.payment-failed}")
    private String paymentFailedTopic;

    public void processPayment(InventoryReservedEvent event) {

        log.info("Processing payment for orderId: {}", event.getOrderId());

        // Idempotency check
        Optional<Payment> existingPayment =
                paymentRepository.findByOrderId(event.getOrderId());

        if (existingPayment.isPresent()) {
            log.info("Payment already processed for orderId: {}", event.getOrderId());
            return;
        }

        try {

            Payment payment = new Payment();
            payment.setOrderId(event.getOrderId());
            payment.setAmount(event.getPrice());

            // Deterministic payment logic
            boolean isSuccess = event.getPrice() < 5000;

            payment.setStatus(isSuccess ? "SUCCESS" : "FAILED");

            payment = paymentRepository.save(payment);

            if (isSuccess) {

                PaymentCompletedEvent completedEvent =
                        new PaymentCompletedEvent(
                                event.getOrderId(),
                                event.getProductId(),
                                event.getQuantity(),
                                payment.getId().toString(),
                                payment.getStatus(),
                                "Payment completed successfully"
                        );

                kafkaTemplate.send(
                        paymentCompletedTopic,
                        String.valueOf(payment.getOrderId()),
                        completedEvent
                );

                log.info("Payment SUCCESS event published for orderId: {}", payment.getOrderId());

            } else {

                PaymentFailedEvent failedEvent =
                        new PaymentFailedEvent(
                                payment.getOrderId(),
                                event.getProductId(),
                                event.getQuantity(),
                                "Payment declined"
                        );

                kafkaTemplate.send(
                        paymentFailedTopic,
                        String.valueOf(payment.getOrderId()),
                        failedEvent
                );

                log.info("Payment FAILED event published for orderId: {}", payment.getOrderId());
            }

        } catch (Exception e) {

            log.error("Payment processing error for orderId: {}", event.getOrderId(), e);

            PaymentFailedEvent failedEvent =
                    new PaymentFailedEvent(
                            event.getOrderId(),
                            event.getProductId(),
                            event.getQuantity(),
                            "Payment processing error"
                    );

            kafkaTemplate.send(
                    paymentFailedTopic,
                    String.valueOf(event.getOrderId()),
                    failedEvent
            );
        }
    }
}