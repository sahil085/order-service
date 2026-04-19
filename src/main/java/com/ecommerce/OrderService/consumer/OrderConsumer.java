package com.ecommerce.OrderService.consumer;

import com.ecommerce.eventDTO.OrderEvent;
import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.enums.OrderStatus;
import com.ecommerce.OrderService.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final OrderRepository repo;

    @KafkaListener(topics = "payment-initiated", groupId = "order-group")
    public void handlePaymentInitiated(OrderEvent event) {

        log.info("Payment initiated for order={} session={}",
                event.getOrderId(), event.getStripeCheckoutSessionId());

        Order order = repo.findById(event.getOrderId())
                .orElseThrow();

        order.setStatus(OrderStatus.PAYMENT_PENDING);
        repo.save(order);
    }

    @KafkaListener(topics = "payment-success", groupId = "order-group")
    public void handleSuccess(OrderEvent event) {

        log.info("Payment success for order={}", event.getOrderId());

        Order order = repo.findById(event.getOrderId())
                .orElseThrow();

        order.setStatus(OrderStatus.SUCCESS);
        repo.save(order);
    }

    @KafkaListener(topics = {"payment-failed", "inventory-failed"}, groupId = "order-group")
    public void handleFailure(OrderEvent event) {

        log.error("Order failed for order={}", event.getOrderId());

        Order order = repo.findById(event.getOrderId())
                .orElseThrow();

        order.setStatus(OrderStatus.FAILED);
        repo.save(order);
    }
}
