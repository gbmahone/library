package com.example.biblioteca.controller;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<Page<BookDTO>> findBooks(Pageable pageable){
        Page<BookDTO> dto = bookService.findBooks(pageable);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookDTO>> findByTitle(@RequestParam("title") String title){
        List<BookDTO> dtos = bookService.findByTitle(title);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/price")
    public ResponseEntity<List<BookDTO>> findByPriceBetween(@RequestParam Double min,@RequestParam Double max){

        List<BookDTO> dtos = bookService.findByPriceBetween(min, max);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> findById(@PathVariable Long id){
        BookDTO dto = bookService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<BookDTO> save(@Valid @RequestBody BookDTO bookDTO){
        BookDTO dto = bookService.save(bookDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> update(@PathVariable Long id, @Valid @RequestBody BookDTO bookDTO){
        BookDTO dto = bookService.update(id, bookDTO);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/author")
    public ResponseEntity<Page<BookDTO>> findByAuthor(
            @RequestParam String name,
            Pageable pageable
    ) {
        Page<BookDTO> dto = bookService.findByAuthor(name, pageable);
        return ResponseEntity.ok(dto);
    }
}
