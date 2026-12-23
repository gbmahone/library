package com.example.biblioteca.repository;

import com.example.biblioteca.model.Author;
import com.example.biblioteca.model.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldFindPartialTitleIgnoringCaseAndPaginate() {
        String titlePrefix = "lib123" + UUID.randomUUID().toString().replace("-", "");
        persistBook(titlePrefix + " Clean Architecture");
        persistBook(titlePrefix + " Clean Code");
        entityManager.flush();

        String partialTitleInUpperCase = titlePrefix.toUpperCase();
        PageRequest firstPageRequest = PageRequest.of(
                0,
                1,
                Sort.by(Sort.Direction.ASC, "title")
        );

        Page<Book> firstPage = bookRepository.findByTitleContainingIgnoreCase(
                partialTitleInUpperCase,
                firstPageRequest
        );
        Page<Book> secondPage = bookRepository.findByTitleContainingIgnoreCase(
                partialTitleInUpperCase,
                PageRequest.of(1, 1, Sort.by(Sort.Direction.ASC, "title"))
        );

        assertEquals(2, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
        assertEquals(1, firstPage.getSize());
        assertEquals(titlePrefix + " Clean Architecture", firstPage.getContent().get(0).getTitle());
        assertEquals(titlePrefix + " Clean Code", secondPage.getContent().get(0).getTitle());
    }

    @Test
    void shouldReturnEmptyPageWhenTitleDoesNotMatch() {
        String unmatchedTitle = "lib123" + UUID.randomUUID().toString().replace("-", "");

        Page<Book> result = bookRepository.findByTitleContainingIgnoreCase(
                unmatchedTitle,
                PageRequest.of(0, 5)
        );

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
    }

    @Test
    void shouldIncludeMinimumAndMaximumPriceInRange() {
        double minimumPrice = uniquePriceRangeBase();
        double maximumPrice = minimumPrice + 2.0;

        persistBook("LIB-124 minimum boundary", minimumPrice);
        persistBook("LIB-124 maximum boundary", maximumPrice);
        persistBook("LIB-124 below boundary", minimumPrice - 1.0);
        persistBook("LIB-124 above boundary", maximumPrice + 1.0);
        entityManager.flush();

        List<Book> result = bookRepository.findByPriceBetween(minimumPrice, maximumPrice);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(book -> book.getPrice() == minimumPrice));
        assertTrue(result.stream().anyMatch(book -> book.getPrice() == maximumPrice));
    }

    private void persistBook(String title) {
        persistBook(title, 10.0);
    }

    private void persistBook(String title, double price) {
        persistBook(title, price, 100L);
    }

    private void persistBook(String title, double price, Long pages) {
        Author author = new Author();
        author.setName("LIB-123 Test Author");
        author.setNationality("Test");
        author.setBirthDate(LocalDate.of(1980, 1, 1));
        entityManager.persist(author);

        Book book = new Book();
        book.setTitle(title);
        book.setPrice(price);
        book.setPages(pages);
        book.setAuthor(author);
        entityManager.persist(book);
    }

    private double uniquePriceRangeBase() {
        long offset = Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 1_000_000_000L);
        return 1_000_000_000_000.0 + offset;
    }
}
