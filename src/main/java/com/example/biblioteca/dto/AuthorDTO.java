package com.example.biblioteca.dto;

import com.example.biblioteca.model.Author;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthorDTO {

    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String nationality;

    @NotNull
    private LocalDate birthDate;

    public AuthorDTO(Author author) {
        this.id = author.getId();
        this.name = author.getName();
        this.nationality = author.getNationality();
        this.birthDate = author.getBirthDate();
    }
}
