package com.ecommerce.OrderService.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CheckoutResponse {

    private String user;
    private List<OrderSummary> orders;

    @Data @Builder
    public static class OrderSummary {
        private Long orderId;
        private Long productId;
        private Integer quantity;
        private String status;
    }
}