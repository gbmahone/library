package com.example.biblioteca.service.exceptions;

public class InvalidPriceRangeException extends RuntimeException{

    public InvalidPriceRangeException(String message) {
        super(message);
    }
}
