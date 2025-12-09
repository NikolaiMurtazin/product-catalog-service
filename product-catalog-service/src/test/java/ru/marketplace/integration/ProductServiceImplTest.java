package ru.marketplace.integration;

import org.springframework.beans.factory.annotation.Autowired;
import ru.marketplace.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.marketplace.repository.ProductRepository;
import ru.marketplace.service.ProductService;
import ru.marketplace.service.dto.SearchCriteria;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ProductServiceImplTest extends BaseIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @DisplayName("Поиск продукта по ID (данные из миграции)")
    void getProductById_ProductExists_ReturnsProduct() {
        Product book = productRepository.search(new SearchCriteria("Книги", null, null, null)).get(0);

        Optional<Product> result = productService.getProductById(book.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Книга 'Чистая Архитектура'");
    }

    @Test
    @DisplayName("Сохранение нового продукта")
    void addProduct_ValidProduct_SavesToDb() {
        Product newProduct = new Product(null, "Spring Test", "IT", "Vendor", 100.0, 1);

        Product savedProduct = productService.addProduct(newProduct);

        assertThat(savedProduct.getId()).isNotNull();
        assertThat(productRepository.findById(savedProduct.getId())).isPresent();
    }
}