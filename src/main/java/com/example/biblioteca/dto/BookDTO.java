package com.example.biblioteca.dto;

import com.example.biblioteca.model.Book;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;

public class BookDTO {

    private Long id;

    @Schema(
            description = "Title of the book",
            example = "Clean Code"
    )
    @NotBlank(message = "Title is required")
    private String title;

    @Schema(
            description = "Price of the book",
            example = "89.90"
    )
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    private Double price;

    @NotNull(message = "Pages is required")
    @Positive(message = "Pages must be greater than zero")
    private Long pages;

    @NotNull(message = "Author is required")
    @Positive(message = "Author ID must be greater than zero")
    private Long authorId;

    public BookDTO(){
    }

    public BookDTO(Book book) {
        this.id = book.getId();;
        this.title = book.getTitle();
        this.price = book.getPrice();
        this.pages = book.getPages();

        if (book.getAuthor() != null) {
            this.authorId = book.getAuthor().getId();
        }
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Long getPages() {
        return pages;
    }

    public void setPages(Long pages) {
        this.pages = pages;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
