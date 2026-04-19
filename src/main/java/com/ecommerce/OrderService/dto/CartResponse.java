package com.ecommerce.OrderService.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CartResponse {

    private Long cartId;
    private String user;

    private List<Item> items;

    @Data @Builder
    public static class Item {
        private Long productId;
        private Integer quantity;
    }
}