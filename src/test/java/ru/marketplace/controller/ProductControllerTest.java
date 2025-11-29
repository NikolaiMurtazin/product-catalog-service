package ru.marketplace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.marketplace.dto.ProductDto;
import ru.marketplace.exception.GlobalExceptionHandler;
import ru.marketplace.mapper.ProductMapper;
import ru.marketplace.model.Product;
import ru.marketplace.service.ProductService;
import ru.marketplace.service.dto.SearchCriteria;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ProductService productService;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /products/{id} - успех")
    void getProductById_ShouldReturnProduct() throws Exception {
        Long id = 1L;
        Product product = new Product(id, "Test", "Cat", "Brand", 100.0, 10);
        ProductDto dto = new ProductDto(id, "Test", "Cat", "Brand", 100.0, 10);

        when(productService.getProductById(id)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(dto);

        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    @DisplayName("POST /products - создание товара")
    void createProduct_ShouldReturnCreated() throws Exception {
        ProductDto inputDto = new ProductDto(null, "New", "Cat", "Brand", 200.0, 5);
        Product savedProduct = new Product(10L, "New", "Cat", "Brand", 200.0, 5);
        ProductDto resultDto = new ProductDto(10L, "New", "Cat", "Brand", 200.0, 5);

        when(productMapper.toEntity(any())).thenReturn(savedProduct);
        when(productService.addProduct(any())).thenReturn(savedProduct);
        when(productMapper.toDto(savedProduct)).thenReturn(resultDto);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L));
    }

    @Test
    @DisplayName("GET /products - поиск")
    void searchProducts_ShouldReturnList() throws Exception {
        when(productService.searchProducts(any(SearchCriteria.class))).thenReturn(List.of());
        when(productMapper.toDtoList(any())).thenReturn(List.of());

        mockMvc.perform(get("/products")
                        .param("minPrice", "100"))
                .andExpect(status().isOk());
    }
}