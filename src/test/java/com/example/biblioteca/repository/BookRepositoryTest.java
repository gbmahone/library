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

    private void persistBook(String title) {
        Author author = new Author();
        author.setName("LIB-123 Test Author");
        author.setNationality("Test");
        author.setBirthDate(LocalDate.of(1980, 1, 1));
        entityManager.persist(author);

        Book book = new Book();
        book.setTitle(title);
        book.setPrice(10.0);
        book.setPages(100L);
        book.setAuthor(author);
        entityManager.persist(book);
    }
}
