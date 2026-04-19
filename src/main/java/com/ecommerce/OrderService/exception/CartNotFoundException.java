package com.ecommerce.OrderService.exception;

public class CartNotFoundException extends RuntimeException {
    public CartNotFoundException(String msg){ super(msg); }
}