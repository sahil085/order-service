package com.ecommerce.OrderService.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String msg){ super(msg); }
}