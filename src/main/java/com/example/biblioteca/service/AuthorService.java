package com.example.biblioteca.service;

import com.example.biblioteca.dto.AuthorBooksDTO;
import com.example.biblioteca.dto.AuthorDTO;
import com.example.biblioteca.model.Author;
import com.example.biblioteca.repository.AuthorRepository;
import com.example.biblioteca.service.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hibernate.query.results.Builders.entity;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<AuthorDTO> findAuthors(){
        List<Author> authors = authorRepository.findAll();

        List<AuthorDTO> authorDtos = new ArrayList<>();

        for (Author author: authors){
            authorDtos.add(new AuthorDTO(author));
        }
        return authorDtos;
    }

    public AuthorDTO findById(Long id){

        Optional<Author> optionalAuthor = authorRepository.findById(id);

        if (optionalAuthor.isPresent()){
            return new AuthorDTO(optionalAuthor.get());
        }
        throw new ResourceNotFoundException(id);


    }

    private void updateData(Author entity, AuthorDTO dto) {
        entity.setName(dto.getName());
        entity.setNationality(dto.getNationality());
        entity.setBirthDate(dto.getBirthDate());
    }

    public AuthorDTO save(AuthorDTO authorDTO){
        Author author = new Author();
        updateData(author, authorDTO);

        Author savedAuthor = authorRepository.save(author);

        return new AuthorDTO(savedAuthor);
    }

    public AuthorDTO update(Long id, AuthorDTO authorDTO){
        try {
            Author entity = authorRepository.getReferenceById(id);
            updateData(entity, authorDTO);

            Author savedAuthor = authorRepository.save(entity);

            return new AuthorDTO(savedAuthor);
        }catch (EntityNotFoundException e) {
        throw new ResourceNotFoundException(id);
        }
    }

    public void delete(Long id) {

        try {
        authorRepository.deleteById(id);
        } catch (EmptyResultDataAccessException e){
            throw new ResourceNotFoundException(id);
        }

    }

    public List<AuthorBooksDTO> findAuthorsWithQuantityBooks() {
        return authorRepository.findAuthorsWithQuantityBooks();
    }

}
