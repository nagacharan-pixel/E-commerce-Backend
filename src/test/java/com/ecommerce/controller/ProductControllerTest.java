package com.ecommerce.controller;

import com.ecommerce.model.dto.ApiResponse;
import com.ecommerce.model.dto.PagedResponse;
import com.ecommerce.model.dto.ProductDTO;
import com.ecommerce.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller layer tests using @WebMvcTest.
 * Tests REST endpoint contracts without starting a full application context.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/products - Should return paginated products")
    void shouldGetAllProducts() throws Exception {
        // Given
        ProductDTO product = ProductDTO.builder()
                .id(1L)
                .name("Test Product")
                .price(new BigDecimal("29.99"))
                .stock(100)
                .categoryId(1L)
                .categoryName("Electronics")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        PagedResponse<ProductDTO> pagedResponse = PagedResponse.<ProductDTO>builder()
                .content(List.of(product))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();

        when(productService.getAllProducts(any())).thenReturn(pagedResponse);

        // When & Then
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Test Product"))
                .andExpect(jsonPath("$.data.content[0].price").value(29.99))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/products/{id} - Should return product details")
    void shouldGetProductById() throws Exception {
        // Given
        ProductDTO product = ProductDTO.builder()
                .id(1L)
                .name("iPhone 15 Pro")
                .description("Apple iPhone 15 Pro 256GB")
                .price(new BigDecimal("999.99"))
                .stock(50)
                .sku("ELEC-IPH15P")
                .categoryId(7L)
                .categoryName("Smartphones")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productService.getProductById(1L)).thenReturn(product);

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("iPhone 15 Pro"))
                .andExpect(jsonPath("$.data.sku").value("ELEC-IPH15P"));
    }

    @Test
    @DisplayName("POST /api/products - Should create product")
    void shouldCreateProduct() throws Exception {
        // Given
        String requestJson = """
                {
                    "name": "New Product",
                    "description": "A new product",
                    "price": 49.99,
                    "stock": 100,
                    "sku": "NEW-SKU",
                    "categoryId": 1
                }
                """;

        ProductDTO created = ProductDTO.builder()
                .id(21L)
                .name("New Product")
                .description("A new product")
                .price(new BigDecimal("49.99"))
                .stock(100)
                .sku("NEW-SKU")
                .categoryId(1L)
                .categoryName("Electronics")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(productService.createProduct(any())).thenReturn(created);

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("New Product"))
                .andExpect(jsonPath("$.data.id").value(21));
    }

    @Test
    @DisplayName("POST /api/products - Should return 400 for invalid request")
    void shouldReturn400ForInvalidRequest() throws Exception {
        // Given - missing required fields
        String requestJson = """
                {
                    "description": "Missing name and price"
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("DELETE /api/products/{id} - Should soft delete product")
    void shouldDeleteProduct() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Product deleted successfully"));
    }
}
