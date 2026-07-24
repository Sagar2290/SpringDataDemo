package com.example.SpringDataDemo.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String errorMsg) {
        super(errorMsg);
    }
}
