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
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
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

    @Test
    void shouldFindBooksByTitle(){
        Book book1 = new Book();
        book1.setTitle("Clean Code");

        Book book2 = new Book();
        book2.setTitle("Clean Architecture");

        when(bookRepository.findByTitleContainingIgnoreCase("clean"))
                .thenReturn(List.of(book1, book2));

        List<BookDTO> result = bookService.findByTitle("clean");

        assertEquals(2, result.size());

        verify(bookRepository)
                .findByTitleContainingIgnoreCase("clean");
    }

    @Test
    void shouldReturnEmptyListWhenNoBookIsFoundByTitle(){
        when(bookRepository.findByTitleContainingIgnoreCase("java")).thenReturn(List.of());

        List<BookDTO> result = bookService.findByTitle("java");

        assertEquals(0, result.size());
        verify(bookRepository).findByTitleContainingIgnoreCase("java");
    }

    @Test
    void shouldFindBooksByPriceBetween(){
        Book book1 = new Book();
        book1.setTitle("Clean Code");
        book1.setPrice(89.90);

        Book book2 = new Book();
        book2.setTitle("Clean Architecture");
        book2.setPrice(79.90);

        when(bookRepository.findByPriceBetween(50.0, 100.0)).thenReturn(List.of(book1, book2));

        List<BookDTO> result = bookService.findByPriceBetween(50.0, 100.0);

        assertEquals(2, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());

        verify(bookRepository).findByPriceBetween(50.0, 100.0);
    }

    @Test
    void shouldReturnEmptyListWhenNoBookIsFoundByPrice(){
        when(bookRepository.findByPriceBetween(100.0, 200.0)).thenReturn(List.of());

        List<BookDTO> result = bookService.findByPriceBetween(100.0, 200.0);

        assertEquals(0,result.size());

        verify(bookRepository).findByPriceBetween(100., 200.0);
    }

    @Test
    void shouldDeleteBook() {

        bookService.delete(1L);

        verify(bookRepository).deleteById(1L);
    }
}