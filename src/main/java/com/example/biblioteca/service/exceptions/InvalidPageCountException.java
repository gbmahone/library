package com.example.biblioteca.service.exceptions;

public class InvalidPageCountException extends RuntimeException{

    public InvalidPageCountException(String message){
        super(message);
    }
}
