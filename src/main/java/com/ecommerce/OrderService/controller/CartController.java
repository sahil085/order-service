package com.ecommerce.OrderService.controller;

import com.ecommerce.OrderService.common.ApiResponseBuilder;
import com.ecommerce.OrderService.dto.CartRequest;
import com.ecommerce.OrderService.dto.UpdateCartItemRequest;
import com.ecommerce.OrderService.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService service;

    @PostMapping("/add")
    public ResponseEntity<?> addItems(@Valid @RequestBody CartRequest req) {

        log.info("API: Add items to cart");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.addItems(req),
                        "Items added",
                        HttpStatus.OK
                )
        );
    }

    @PutMapping("/replace")
    public ResponseEntity<?> replace(@Valid @RequestBody CartRequest req) {

        log.info("API: Replace cart");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.replaceCart(req),
                        "Cart replaced",
                        HttpStatus.OK
                )
        );
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@Valid @RequestBody UpdateCartItemRequest req) {

        log.info("API: Update cart item");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.updateItem(req),
                        "Item updated",
                        HttpStatus.OK
                )
        );
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> remove(@PathVariable Long productId) {

        log.info("API: Remove item from cart");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.removeItem(productId),
                        "Item removed",
                        HttpStatus.OK
                )
        );
    }

    @GetMapping
    public ResponseEntity<?> getCart() {

        log.info("API: Get cart");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.getCart(),
                        "Cart fetched",
                        HttpStatus.OK
                )
        );
    }
}