package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that {@link com.example.catalog.controller.GlobalExceptionHandler}
 * turns invalid requests into RFC 7807 Problem Detail responses.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void missingRatingReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/titles"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Missing request parameter"))
                .andExpect(jsonPath("$.detail").value("Required parameter 'rating' is missing"));
    }

    @Test
    void nonNumericRatingReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/titles").param("rating", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request parameter"))
                .andExpect(jsonPath("$.detail").value("Parameter 'rating' must be a valid number"));
    }
}
