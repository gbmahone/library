package com.example.biblioteca.service;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.model.Author;
import com.example.biblioteca.model.Book;
import com.example.biblioteca.repository.AuthorRepository;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.service.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void shouldFindBookById() {

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        BookDTO result = bookService.findById(1L);

        assertEquals("Clean Code", result.getTitle());

        verify(bookRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenBookDoesNotExist() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookService.findById(1L)
        );

        verify(bookRepository).findById(1L);
    }

    @Test
    void shouldSaveBook() {

        BookDTO bookDTO = mock(BookDTO.class);

        Author author = new Author();

        when(bookDTO.getAuthorId())
                .thenReturn(1L);

        when(bookDTO.getTitle())
                .thenReturn("Clean Code");

        when(bookDTO.getPrice())
                .thenReturn(89.90);

        when(bookDTO.getPages())
                .thenReturn(464L);

        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(author));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookDTO result = bookService.save(bookDTO);

        assertEquals("Clean Code", result.getTitle());

        verify(authorRepository).findById(1L);

        verify(bookRepository).save(any(Book.class));
    }
}