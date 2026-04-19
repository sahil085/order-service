package com.ecommerce.OrderService.exception;

import com.ecommerce.OrderService.common.ApiResponseBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<?> notFound(OrderNotFoundException ex) {
        return ResponseEntity.status(404)
                .body(ApiResponseBuilder.error(ex.getMessage(), List.of(), HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<?> unauthorized(UnauthorizedActionException ex) {
        return ResponseEntity.status(403)
                .body(ApiResponseBuilder.error(ex.getMessage(), List.of(), HttpStatus.FORBIDDEN));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> generic(Exception ex) {
        return ResponseEntity.status(500)
                .body(ApiResponseBuilder.error("Internal error", List.of(), HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<?> cartNotFound(CartNotFoundException ex) {
        return ResponseEntity.status(404)
                .body(ApiResponseBuilder.error(ex.getMessage(), List.of(), HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(EmptyCartException.class)
    public ResponseEntity<?> emptyCart(EmptyCartException ex) {
        return ResponseEntity.badRequest()
                .body(ApiResponseBuilder.error(ex.getMessage(), List.of(), HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> runtime(RuntimeException ex) {

        return ResponseEntity.badRequest()
                .body(ApiResponseBuilder.error(
                        ex.getMessage(),
                        List.of(),
                        HttpStatus.BAD_REQUEST
                ));
    }
}