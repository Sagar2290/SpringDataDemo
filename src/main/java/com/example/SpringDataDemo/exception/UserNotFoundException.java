package com.example.SpringDataDemo.exception;

public class UserNotFoundException extends RuntimeException{
    public  UserNotFoundException(String errorMsg) {
        super(errorMsg);
    }
}
