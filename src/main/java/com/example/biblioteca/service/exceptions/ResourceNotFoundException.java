package com.example.biblioteca.service.exceptions;

import lombok.Lombok;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(Long id){
    super("Resource not found. Id: " + id);
    }
}
