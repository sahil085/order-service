package com.ecommerce.OrderService.service;

import com.ecommerce.OrderService.dto.OrderResponse;
import com.ecommerce.OrderService.entity.Cart;
import com.ecommerce.OrderService.entity.CartItem;
import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.entity.OrderItem;
import com.ecommerce.OrderService.enums.OrderStatus;
import com.ecommerce.OrderService.producer.EventPublisher;
import com.ecommerce.OrderService.repository.CartRepository;
import com.ecommerce.OrderService.repository.OrderRepository;
import com.ecommerce.OrderService.util.UserContext;
import com.ecommerce.eventDTO.OrderEvent;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CheckoutService {

    private final CartRepository cartRepo;
    private final OrderRepository orderRepo;
    private final EventPublisher publisher;

    public OrderResponse checkout() {

        if (!"ROLE_CUSTOMER".equals(UserContext.getRole())) {
            throw new RuntimeException("Only customers can checkout");
        }

        String user = UserContext.getUser();
        log.info("Checkout started for user={}", user);

        Cart cart = cartRepo.findByUserEmail(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUserEmail(user);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        double total = 0.0;

        List<OrderItem> items = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {

            log.info("Processing cart item productId={}", cartItem.getProductId());

            double price = 100.0; // TODO: fetch from inventory later

            OrderItem item = OrderItem.builder()
                    .productId(cartItem.getProductId())
                    .quantity(cartItem.getQuantity())
                    .price(price)
                    .order(order)
                    .build();

            total += price * cartItem.getQuantity();
            items.add(item);
        }

        order.setItems(items);
        order.setTotalAmount(total);

        orderRepo.save(order);

        log.info("Order created with id={}, total={}", order.getId(), total);

        // 🔥 SINGLE EVENT FOR WHOLE ORDER
        OrderEvent event = OrderEvent.builder()
                .orderId(order.getId())
                .items(items.stream()
                        .map(i -> OrderEvent.Item.builder()
                                .productId(i.getProductId())
                                .quantity(i.getQuantity())
                                .build())
                        .toList())
                .user(user)
                .status("CREATED")
                .correlationId(MDC.get("X-Correlation-Id"))
                .totalAmount(BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP))
                .amountCents(BigDecimal.valueOf(total).multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact())
                .currency("inr")
                .build();

        publisher.publish("order-created", event);

        // clear cart
        cart.getItems().clear();
        cartRepo.save(cart);

        return map(order);
    }

    private OrderResponse map(Order order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .items(order.getItems().stream()
                        .map(i -> OrderResponse.Item.builder()
                                .productId(i.getProductId())
                                .quantity(i.getQuantity())
                                .price(i.getPrice())
                                .build())
                        .toList())
                .build();
    }
}
