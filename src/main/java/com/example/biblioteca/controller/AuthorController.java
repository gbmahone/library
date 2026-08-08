package com.example.biblioteca.controller;

import com.example.biblioteca.dto.AuthorBooksDTO;
import com.example.biblioteca.dto.AuthorDTO;
import com.example.biblioteca.service.AuthorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Authors",
        description = "Operations related to authors"
)
@RestController
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService){
        this.authorService = authorService;
    }

    @GetMapping
    public ResponseEntity<List<AuthorDTO>> findAuthors(){
        List<AuthorDTO> dtos = authorService.findAuthors();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping ("/{id}")
    public ResponseEntity<AuthorDTO> findById(@PathVariable Long id){
        AuthorDTO dto = authorService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<AuthorDTO> save(@Valid @RequestBody AuthorDTO authorDTO){
        AuthorDTO dto = authorService.save(authorDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuthorDTO> update(@PathVariable Long id, @Valid @RequestBody AuthorDTO authorDTO){
        AuthorDTO dto = authorService.update(id, authorDTO);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        authorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/books-count")
    public ResponseEntity<List<AuthorBooksDTO>> findAuthorsWithQuantityBooks() {
        List<AuthorBooksDTO> dtos = authorService.findAuthorsWithQuantityBooks();
        return ResponseEntity.ok(dtos);
    }

}
