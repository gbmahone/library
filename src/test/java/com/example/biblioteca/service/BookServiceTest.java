package com.example.biblioteca.service;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.kafka.BookEventProducer;
import com.example.biblioteca.model.Author;
import com.example.biblioteca.model.Book;
import com.example.biblioteca.repository.AuthorRepository;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.service.exceptions.InvalidPageCountException;
import com.example.biblioteca.service.exceptions.InvalidPriceRangeException;
import com.example.biblioteca.service.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private BookEventProducer bookEventProducer;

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

        PageRequest pageable = PageRequest.of(0, 2);
        Page<Book> books = new PageImpl<>(List.of(book1, book2), pageable, 2);

        when(bookRepository.findByTitleContainingIgnoreCase("clean", pageable))
                .thenReturn(books);

        Page<BookDTO> result = bookService.findByTitle("clean", pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("Clean Code", result.getContent().get(0).getTitle());
        assertEquals(0, result.getNumber());
        assertEquals(2, result.getSize());

        verify(bookRepository).findByTitleContainingIgnoreCase("clean", pageable);
    }

    @Test
    void shouldFindBooksByMinPages() {
        Book book1 = new Book();
        book1.setTitle("Clean Code");
        book1.setPages(464L);

        Book book2 = new Book();
        book2.setTitle("Clean Architecture");
        book2.setPages(300L);

        PageRequest pageable = PageRequest.of(0, 2);

        Page<Book> books = new PageImpl<>(
                List.of(book1, book2), pageable, 2
        );

        when(bookRepository.findBooksByPages(300L, pageable))
                .thenReturn(books);

        Page<BookDTO> result = bookService.findByMinPages(300L, pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals(464L, result.getContent().get(0).getPages());
        assertEquals(300L, result.getContent().get(1).getPages());
        assertEquals(0, result.getNumber());
        assertEquals(2, result.getSize());

        verify(bookRepository).findBooksByPages(300L, pageable);
    }

    @Test
    void shouldReturnEmptyPageWhenNoBookIsFoundByTitle(){
        PageRequest pageable = PageRequest.of(0, 5);
        Page<Book> emptyPage = Page.empty(pageable);

        when(bookRepository.findByTitleContainingIgnoreCase("java", pageable))
                .thenReturn(emptyPage);

        Page<BookDTO> result = bookService.findByTitle("java", pageable);

        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        assertEquals(0, result.getNumberOfElements());
        verify(bookRepository).findByTitleContainingIgnoreCase("java", pageable);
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
    void shouldIncludePriceRangeLimits() {
        when(bookRepository.findByPriceBetween(50.0, 50.0)).thenReturn(List.of());

        List<BookDTO> result = bookService.findByPriceBetween(50.0, 50.0);

        assertEquals(0, result.size());
        verify(bookRepository).findByPriceBetween(50.0, 50.0);
    }

    @Test
    void shouldRejectNegativeMinimumPrice() {
        assertThrows(
                InvalidPriceRangeException.class,
                () -> bookService.findByPriceBetween(-1.0, 50.0)
        );

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldRejectNegativeMinPages() {
        assertThrows(
                InvalidPageCountException.class,
                () -> bookService.findByMinPages(-1L, PageRequest.of(0, 10))
        );

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldRejectNegativeMaximumPrice() {
        assertThrows(
                InvalidPriceRangeException.class,
                () -> bookService.findByPriceBetween(10.0, -1.0)
        );

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldRejectMinimumPriceGreaterThanMaximumPrice() {
        assertThrows(
                InvalidPriceRangeException.class,
                () -> bookService.findByPriceBetween(50.0, 10.0)
        );

        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldDeleteBook() {

        bookService.delete(1L);

        verify(bookRepository).deleteById(1L);
    }
}
