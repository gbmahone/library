package com.example.biblioteca.controller;

import com.example.biblioteca.resources.exceptions.ResourceExceptionHandler;
import com.example.biblioteca.service.BookService;
import com.example.biblioteca.service.exceptions.InvalidPriceRangeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController)
                .setControllerAdvice(new ResourceExceptionHandler())
                .build();
    }

    @Test
    void shouldSearchBooksByPriceRangeUsingNewEndpointAndParameterNames() throws Exception {
        when(bookService.findByPriceBetween(10.0, 50.0)).thenReturn(List.of());

        mockMvc.perform(get("/books/search/price")
                        .param("minPrice", "10")
                        .param("maxPrice", "50"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(bookService).findByPriceBetween(10.0, 50.0);
    }

    @Test
    void shouldPreserveLegacyPriceSearchEndpoint() throws Exception {
        when(bookService.findByPriceBetween(10.0, 50.0)).thenReturn(List.of());

        mockMvc.perform(get("/books/price")
                        .param("min", "10")
                        .param("max", "50"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(bookService).findByPriceBetween(10.0, 50.0);
    }

    @ParameterizedTest
    @CsvSource({
            "-1.0, 50.0",
            "10.0, -1.0",
            "50.0, 10.0"
    })
    void shouldReturnBadRequestWhenPriceRangeIsInvalid(
            double minPrice,
            double maxPrice
    ) throws Exception {
        when(bookService.findByPriceBetween(minPrice, maxPrice))
                .thenThrow(new InvalidPriceRangeException("Invalid price range"));

        mockMvc.perform(get("/books/search/price")
                        .param("minPrice", Double.toString(minPrice))
                        .param("maxPrice", Double.toString(maxPrice)))
                .andExpect(status().isBadRequest());
    }
}
