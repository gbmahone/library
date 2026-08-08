package com.example.biblioteca.dto;

import lombok.Getter;

@Getter
public class AuthorBooksDTO {

    private String authorName;
    private Long quantityBooks;

    public AuthorBooksDTO(String authorName, Long quantityBooks) {
        this.authorName = authorName;
        this.quantityBooks = quantityBooks;
    }
}
