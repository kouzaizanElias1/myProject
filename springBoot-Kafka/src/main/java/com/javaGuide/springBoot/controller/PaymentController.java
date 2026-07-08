package com.javaGuide.springBoot.controller;

import com.javaGuide.springBoot.payload.Payment;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentController(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publishPayment(@RequestBody Payment payment) {
        // Publishes directly to the topic defined in your PaymentConsumer
        kafkaTemplate.send("payments_topic", payment);
        return ResponseEntity.ok("Payment event sent to Kafka topic safely!");
    }
}