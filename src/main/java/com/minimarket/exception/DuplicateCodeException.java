package com.minimarket.exception;

// Lab 8 - bài 2 - (a) tạo MiniMarketException, DuplicateCodeException, InvalidProductException trong com.minimarket.exception;
public class DuplicateCodeException extends MiniMarketException {
    public DuplicateCodeException(String message) {
        super(message);
    }

    public DuplicateCodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
