package com.ecommerce.OrderService.producer;

import com.ecommerce.eventDTO.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderCreated(OrderEvent event) {

        log.info("Publishing order-created event: {}", event);

        kafkaTemplate.send("order-created", event);
    }

    public void publishOrderFailed(OrderEvent event) {
        kafkaTemplate.send("order-failed", event);
    }
}