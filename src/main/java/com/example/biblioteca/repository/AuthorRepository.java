package com.example.biblioteca.repository;

import com.example.biblioteca.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AuthorRepository  extends JpaRepository<Author, Long> {

    @Query("""
    SELECT DISTINCT a
    FROM Author a
    JOIN a.books b
    WHERE b.price > :price
""")
    List<Author> findAuthorsWithBooksMoreExpensiveThan(
            @Param("price") Double price
    );

    @Query("""
    SELECT a 
    FROM Author a
    WHERE a.birthDate < :birthDate
""")
    List<Author> findAuthorsByBirthDate(@Param("birthDate") LocalDate birthDate);
}
