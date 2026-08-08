package com.example.biblioteca.dto;

import lombok.Getter;

@Getter
public class BookSummaryDTO {

    private String title;
    private Double price;
    private String authorName;

    public BookSummaryDTO(String title, Double price, String authorName) {
        this.title = title;
        this.price = price;
        this.authorName = authorName;
    }
}
