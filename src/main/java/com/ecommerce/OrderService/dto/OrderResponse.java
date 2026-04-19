package com.ecommerce.OrderService.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long orderId;
    private String status;
    private Double totalAmount;
    private List<Item> items;

    @Data @Builder
    public static class Item {
        private Long productId;
        private Integer quantity;
        private Double price;
    }
}