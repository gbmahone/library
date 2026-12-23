package com.example.biblioteca.service;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.dto.BookSummaryDTO;
import com.example.biblioteca.kafka.BookEventProducer;
import com.example.biblioteca.model.Author;
import com.example.biblioteca.model.Book;
import com.example.biblioteca.repository.AuthorRepository;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.service.exceptions.InvalidPageCountException;
import com.example.biblioteca.service.exceptions.InvalidPriceRangeException;
import com.example.biblioteca.service.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.annotations.NotFound;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    private final AuthorRepository authorRepository;

    private final BookEventProducer bookEventProducer;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository, BookEventProducer bookEventProducer) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.bookEventProducer = bookEventProducer;

    }

    public Page<BookDTO> findBooks(Pageable pageable) {
        Page<Book> books = bookRepository.findAll(pageable);

        Page<BookDTO> dtos = books.map(BookDTO::new);

        return dtos;
    }

    public Page<BookDTO> findByMinPages(Long minPages, Pageable pageable) {

        if (minPages < 0) {
            throw new InvalidPageCountException(
                    "Minimum number of pages must be non-negative.");
        }

        Page<Book> books = bookRepository.findBooksByPages(minPages, pageable);

        Page<BookDTO> dtos = books.map(BookDTO::new);

        return dtos;
    }

    public Page<BookDTO> findByTitle(String title, Pageable pageable) {
        Page<Book> books = bookRepository.findByTitleContainingIgnoreCase(title, pageable);
        return books.map(BookDTO::new);
    }

    public List<BookDTO> findByPriceBetween(Double min, Double max){

        if (min < 0 || max < 0 || min > max){
            throw new InvalidPriceRangeException("Prices must be non-negative and minPrice must be less than or equal to maxPrice.");
        }

        List<Book> books = bookRepository.findByPriceBetween(min, max);

        List<BookDTO> dtos = books.stream()
                .map(BookDTO::new)
                .toList();

        return dtos;
    }

    public Page<BookSummaryDTO> findBooksMoreExpensiveThan(
            Double price,
            Pageable pageable
    ) {
        return bookRepository.findBooksMoreExpensiveThan(price, pageable);
    }

    public Page<BookDTO> findByAuthor(String name, Pageable pageable) {

        Page<Book> books = bookRepository.findByAuthorName(name, pageable);

        Page<BookDTO> dtos = books.map(BookDTO::new);

        return dtos;
    }

    public BookDTO save(BookDTO bookDTO) {
       if (bookRepository.existsByTitle(bookDTO.getTitle())){
           throw new IllegalArgumentException("Title already exist!");
       }

        Book book = new Book();
        updateData(book, bookDTO);

        Book savedBook = bookRepository.save(book);

        bookEventProducer.publicarCadastro(
                savedBook.getId(),
                savedBook.getTitle()
        );

        return new BookDTO(savedBook);
    }

    public BookDTO findById(Long id) {

        Optional<Book> optionalBook = bookRepository.findById(id);

        if (optionalBook.isPresent()){
            return new BookDTO(optionalBook.get());
        }
        throw new ResourceNotFoundException(id);
    }

    private void updateData(Book entity, BookDTO dto) {
        Optional<Author> optionalAuthor = authorRepository.findById(dto.getAuthorId());

        if (optionalAuthor.isPresent()){
            entity.setAuthor(optionalAuthor.get());
        }  else {
            throw new ResourceNotFoundException(dto.getAuthorId());
        }

        entity.setTitle(dto.getTitle());
        entity.setPrice(dto.getPrice());
        entity.setPages(dto.getPages());
    }

    public BookDTO update(Long id, BookDTO bookDTO){
        try {
            Book entity = bookRepository.getReferenceById(id);
            updateData(entity, bookDTO);

            Book savedBook = bookRepository.save(entity);

            return new BookDTO(savedBook);
        }catch (EntityNotFoundException  e) {
            throw new ResourceNotFoundException(id);
        }
    }

    public void delete(Long id){
        try{
            bookRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e){
            throw new ResourceNotFoundException(id);
        }
    }

}
