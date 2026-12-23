package com.example.biblioteca.controller;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.dto.BookSummaryDTO;
import com.example.biblioteca.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @GetMapping("/expensive")
    public ResponseEntity<Page<BookSummaryDTO>> findBooksMoreExpensiveThan(
            @RequestParam Double price,
            Pageable pageable
    ) {
        Page<BookSummaryDTO> dtos =
                bookService.findBooksMoreExpensiveThan(price, pageable);

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BookDTO>> findByTitle(
            @RequestParam("title") String title,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<BookDTO> dtos = bookService.findByTitle(title, pageable);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search/pages")
    public ResponseEntity<Page<BookDTO>> findByMinPages(
            @RequestParam("minPages") Long minPages,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<BookDTO> dtos = bookService.findByMinPages(minPages, pageable);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/price")
    public ResponseEntity<List<BookDTO>> findByPriceBetween(@RequestParam Double min,@RequestParam Double max){

        List<BookDTO> dtos = bookService.findByPriceBetween(min, max);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search/price")
    public ResponseEntity<List<BookDTO>> searchByPriceRange(
            @RequestParam("minPrice") Double minPrice,
            @RequestParam("maxPrice") Double maxPrice
    ) {
        List<BookDTO> dtos = bookService.findByPriceBetween(minPrice, maxPrice);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> findById(@PathVariable Long id) {
        BookDTO dto = bookService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<BookDTO> saveBook(
            @Valid
            @RequestBody BookDTO bookDTO
    ) {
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
