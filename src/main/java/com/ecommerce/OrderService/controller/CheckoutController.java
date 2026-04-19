package com.ecommerce.OrderService.controller;

import com.ecommerce.OrderService.common.ApiResponseBuilder;
import com.ecommerce.OrderService.service.CheckoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
@Slf4j
public class CheckoutController {

    private final CheckoutService service;

    @PostMapping
    public ResponseEntity<?> checkout() {

        log.info("API: Checkout triggered");

        return ResponseEntity.ok(
                ApiResponseBuilder.success(
                        service.checkout(),
                        "Checkout successful",
                        HttpStatus.OK
                )
        );
    }
}