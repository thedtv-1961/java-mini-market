package com.minimarket.exception;

// Lab 8 - bài 2 - (a) tạo MiniMarketException, DuplicateCodeException, InvalidProductException trong com.minimarket.exception;
public class MiniMarketException extends RuntimeException {
    public MiniMarketException(String message) {
        super(message);
    }

    public MiniMarketException(String message, Throwable cause) {
        super(message, cause);
    }
}
