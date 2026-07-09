package com.example.biblioteca.service;

import com.example.biblioteca.model.Book;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.service.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findBooks() {
        return bookRepository.findAll();
    }

    public Book save(Book book) {
        return bookRepository.save(book);
    }

    public Book findById(Long id) {

        Optional<Book> optionalBook = bookRepository.findById(id);
        if (optionalBook.isPresent()){
            return optionalBook.get();
        }
        throw new ResourceNotFoundException(id);
    }

    public Book update(Long id, Book book){
        try {
            Book entity = bookRepository.getReferenceById(id);
            updateData(entity, book);
            return bookRepository.save(entity);
        }catch (EntityNotFoundException  e) {
            throw new ResourceNotFoundException(id);
        }
    }

    private void updateData(Book entity, Book book) {
        entity.setTitle(book.getTitle());
        entity.setAuthor(book.getAuthor());
        entity.setPrice(book.getPrice());
        entity.setPages(book.getPages());
    }

    public void delete(Long id){
        try{
            bookRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e){
            throw new ResourceNotFoundException(id);
        }
    }

}