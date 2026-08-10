package com.example.biblioteca;

import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.service.BookService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookTest {

    @Test
    void shouldAddTwoNumbers() {

        int result = 2 + 3;

        assertEquals(5, result);
    }
}