package integration;

import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.JdbcProductRepository;
import repository.ProductRepository;
import service.AuditService;
import service.ProductService;
import service.ProductServiceImpl;
import service.dto.SearchCriteria;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest extends BaseIntegrationTest {

    @Mock
    private AuditService auditService;

    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = new JdbcProductRepository();
        productService = new ProductServiceImpl(productRepository, auditService);
    }

    @Test
    @DisplayName("Поиск продукта по ID")
    void getProductById_ProductExists_ReturnsProduct() {
        SearchCriteria bookCriteria = new SearchCriteria("Книги", null, null, null);
        Product expectedBook = productRepository.search(bookCriteria).get(0);

        Optional<Product> result = productService.getProductById(expectedBook.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo(expectedBook.getName());
    }

    @Test
    @DisplayName("Сохранение нового продукта")
    void addProduct_ValidProduct_SavesToDb() {
        Product newProduct = new Product("Тестовый Товар", "Категория", "Бренд", 199.99, 10);
        long initialCount = productRepository.findAll().size();

        Product savedProduct = productService.addProduct(newProduct);

        assertThat(savedProduct.getId()).isNotNull().isGreaterThan(0);

        Optional<Product> foundInDb = productRepository.findById(savedProduct.getId());
        assertThat(foundInDb).isPresent();
        assertThat(foundInDb.get().getName()).isEqualTo(newProduct.getName());
        assertThat(productRepository.findAll()).hasSize((int) initialCount + 1);
    }

    @Test
    @DisplayName("Удаление продукта")
    void deleteProduct_ProductExists_DeletesFromDb() {
        SearchCriteria bookCriteria = new SearchCriteria("Книги", null, null, null);
        long bookId = productRepository.search(bookCriteria).get(0).getId();
        long initialCount = productRepository.findAll().size();

        productService.deleteProduct(bookId);

        assertThat(productRepository.findById(bookId)).isNotPresent();
        assertThat(productRepository.findAll()).hasSize((int) initialCount - 1);
    }

    @Test
    @DisplayName("Кэширование результатов поиска")
    void searchProducts_SecondCall_ReturnsCachedResult() {
        SearchCriteria criteria = new SearchCriteria("Электроника", null, null, null);

        List<Product> firstCallResults = productService.searchProducts(criteria);
        List<Product> secondCallResults = productService.searchProducts(criteria);

        assertThat(firstCallResults).hasSize(2);
        assertThat(secondCallResults).isEqualTo(firstCallResults);
    }

    @Test
    @DisplayName("Сброс кэша после добавления продукта")
    void searchProducts_AfterAdd_InvalidatesCache() {
        SearchCriteria criteria = new SearchCriteria("Электроника", null, null, null);
        productService.searchProducts(criteria);

        productService.addProduct(new Product("Новый", "Электроника", "Б", 1.0, 1));
        List<Product> resultsAfterAdd = productService.searchProducts(criteria);

        assertThat(resultsAfterAdd).anyMatch(p -> p.getName().equals("Новый"));
    }
}