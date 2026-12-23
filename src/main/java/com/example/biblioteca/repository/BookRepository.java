package com.example.biblioteca.repository;

import com.example.biblioteca.dto.BookSummaryDTO;
import com.example.biblioteca.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    List<Book> findByPriceBetween(Double min, Double max);
    @Query("""
    SELECT b
    FROM Book b
    WHERE b.price > (
        SELECT AVG(b2.price)
        FROM Book b2
    )""")
    List<Book> findBooksAboveAveragePrice();

    @Query("""
    SELECT b
    FROM Book b
    WHERE LOWER(b.author.name) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    Page<Book> findByAuthorName(
            @Param("name") String name,
            Pageable pageable
    );

    @Query("""
        SELECT b
        FROM Book b
        WHERE b.pages >= :pages""")
    Page<Book> findBooksByPages(
            @Param("pages") Long pages, Pageable pageable);

    @Query("""
            SELECT b
            FROM Book b
            JOIN b.author a
            WHERE a.nationality = :nationality""")
    Page<Book> findBooksByNationality(@Param("nationality") String nationality, Pageable pageable);

    @Query("""
            SELECT b
            FROM Book b
            JOIN FETCH b.author""")
    List<Book> findAllWithAuthor();

    @Query("""
            SELECT new com.example.biblioteca.dto.BookSummaryDTO(
            b.title,
            b.price,
            a.name
            )
            FROM Book b
            JOIN b.author a 
            WHERE b.price > :price""")
    Page<BookSummaryDTO> findBooksMoreExpensiveThan(@Param("price") Double price, Pageable pageable);

    Boolean existsByTitle(String title);

    Optional<Book> findByTitle(String title);
}
