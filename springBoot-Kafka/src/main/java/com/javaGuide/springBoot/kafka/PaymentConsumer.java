package com.javaGuide.springBoot.kafka;
import com.javaGuide.springBoot.payload.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.annotation.BackOff; // Note: Capital O
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentConsumer.class);

    // Simulating a DB/Redis to prevent duplicate processing
    private final ConcurrentHashMap<String, Boolean> processedTransactions = new ConcurrentHashMap<>();

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000, multiplier = 2.0),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "payments_topic", groupId = "payment_group_v3")
    public void consume(Payment payment) {
        log.info("Processing Payment: {}", payment.getTransactionId());

        // 1. Idempotency Check (The "Senior" way)
        if (processedTransactions.containsKey(payment.getTransactionId())) {
            log.warn("Duplicate message detected! Skipping: {}", payment.getTransactionId());
            return;
        }

        // 2. Business Logic with potential for Failure
        if (payment.getAmount() < 0) {
            throw new IllegalArgumentException("Invalid amount: DLT immediate");
        }

        if ("RETRY_ME".equals(payment.getStatus())) {
            throw new RuntimeException("Transient network error... Retrying");
        }

        // 3. Mark as Processed
        processedTransactions.put(payment.getTransactionId(), true);
        log.info("Payment SUCCESS: {}", payment.getTransactionId());
    }

    @DltHandler
    public void handleDlt(Payment payment) {
        log.error("PAYMENT MOVED TO DLT: ID {} after all retries.", payment.getTransactionId());
        // Here, a Senior dev would typically save this to a 'failed_orders' DB table
    }
}