package com.minimarket.exception;

// Lab 8 - bài 2 - (a) tạo MiniMarketException, DuplicateCodeException, InvalidProductException trong com.minimarket.exception;
public class InvalidProductException extends MiniMarketException {
    public InvalidProductException(String message) {
        super(message);
    }

    public InvalidProductException(String message, Throwable cause) {
        super(message, cause);
    }
}
