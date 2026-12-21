package com.example.biblioteca.controller;

import com.example.biblioteca.dto.BookDTO;
import com.example.biblioteca.dto.BookSummaryDTO;
import com.example.biblioteca.resources.exceptions.StandardError;
import com.example.biblioteca.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(
        name = "Books",
        description = "Operations related to books"
)
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Parameter(
            name = "page",
            description = "Page number (starts at 0)",
            example = "0"
    )
    @Parameter(
            name = "size",
            description = "Book quantity for page (starts at 0)",
            example = "5"
    )
    @Parameter(
            name = "sort",
            description = "Field and sort direction",
            example = "price,desc"
    )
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

    @Operation(
            summary = "Find a book by ID",
            description = "Returns a book using its unique identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Book found successfully",
                    content = @Content(
                            schema = @Schema(implementation = BookDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found",
                    content = @Content(
                            schema = @Schema(implementation = StandardError.class)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> findById(
            @Parameter(
                    description = "The ID of the book",
                    example = "1"
            )
            @PathVariable Long id
    ) {
        BookDTO dto = bookService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @Operation(
            summary = "Create a new book",
            description = "Creates a new book in the library"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Book created successfully"
            )
    })
    @ApiResponse(
            responseCode = "400",
            description = "Invalid data",
            content = @Content(
                    schema = @Schema(implementation = StandardError.class)
            )
    )
    @PostMapping
    public ResponseEntity<BookDTO> save(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book data",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(
                                    name = "Book example",
                                    value = """
                        {
                          "title": "Clean Code",
                          "price": 89.9,
                          "pages": 464,
                          "authorId": 1
                        }
                        """
                            )
                    )
            )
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

    @Operation(
            summary = "Delete a book",
            description = "Deletes a book by ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Book deleted"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book not found"
            )
    })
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
