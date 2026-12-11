package com.jagadesh.productCommandService.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.productCommandService.dto.ProductRequestDto;
import com.jagadesh.productCommandService.dto.SuccessResponse;
import com.jagadesh.productCommandService.exception.GlobalExceptionHandler;
import com.jagadesh.productCommandService.exception.ProductAlreadyExistsException;
import com.jagadesh.productCommandService.service.ProductCommandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProductCommandControllerBulkTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private ProductCommandService productCommandService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(new productCommandController(productCommandService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void addProductsBulk_returnsOkWithSuccessResponse() throws Exception {
        List<ProductRequestDto> payload = List.of(
                new ProductRequestDto("Phone", "Smart phone", BigDecimal.valueOf(599), ProductCategory.ELECTRONICS),
                new ProductRequestDto("Novel", "Fiction", BigDecimal.valueOf(19), ProductCategory.BOOKS)
        );
        when(productCommandService.addProductsBulk(anyList()))
                .thenReturn(new SuccessResponse("Successfully added 2 products"));

        mockMvc.perform(post("/api/products/command/add/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully added 2 products"));
    }

    @Test
    void addProductsBulk_returnsConflictOnDuplicate() throws Exception {
        List<ProductRequestDto> payload = List.of(
                new ProductRequestDto("Phone", "Smart phone", BigDecimal.valueOf(599), ProductCategory.ELECTRONICS)
        );
        when(productCommandService.addProductsBulk(anyList()))
                .thenThrow(new ProductAlreadyExistsException("Products already exist with names: Phone"));

        mockMvc.perform(post("/api/products/command/add/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Products already exist with names: Phone"));
    }

    @Test
    void addProductsBulk_returnsBadRequestOnValidationFailure() throws Exception {
        when(productCommandService.addProductsBulk(anyList()))
                .thenThrow(new IllegalArgumentException("Product list must not be empty"));

        mockMvc.perform(post("/api/products/command/add/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product list must not be empty"));
    }
}
