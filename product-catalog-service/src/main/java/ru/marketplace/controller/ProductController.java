package ru.marketplace.controller;

import ru.marketplace.dto.ProductDto;
import ru.marketplace.mapper.ProductMapper;
import ru.marketplace.model.Product;
import ru.marketplace.service.ProductService;
import ru.marketplace.service.dto.SearchCriteria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-контроллер для управления каталогом товаров.
 * <p>
 * Предоставляет API для выполнения CRUD-операций над товарами (создание, чтение, обновление, удаление),
 * а также для поиска и фильтрации товаров.
 * Базовый путь для всех эндпоинтов: {@code /products}.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Управление товарами")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    /**
     * Получение товара по его уникальному идентификатору.
     *
     * @param id Идентификатор товара (передается в пути URL).
     * @return {@link ResponseEntity} с {@link ProductDto} и статусом 200 OK, если товар найден.
     * Возвращает 404 Not Found, если товар с таким ID не существует.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить товар по ID")
    public ResponseEntity<ProductDto> getProductById(@PathVariable("id") Long id) {
        return productService.getProductById(id)
                .map(productMapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Поиск товаров по критериям или получение всего списка.
     * <p>
     * Параметры фильтрации передаются через Query Params (например, {@code ?category=Electronics&minPrice=100}).
     * Spring автоматически собирает эти параметры в объект {@link SearchCriteria}.
     * Если параметры не переданы, возвращается список всех товаров.
     *
     * @param criteria Объект, содержащий критерии поиска (категория, бренд, диапазон цен).
     * @return Список найденных товаров в формате {@link ProductDto}.
     */
    @GetMapping
    @Operation(summary = "Поиск товаров или получение всего списка")
    public List<ProductDto> searchProducts(SearchCriteria criteria) {
        List<Product> products = productService.searchProducts(criteria);
        return productMapper.toDtoList(products);
    }

    /**
     * Создание нового товара.
     *
     * @param productDto DTO с данными нового товара. Должен пройти валидацию ({@code @Valid}).
     * @return {@link ResponseEntity} с созданным товаром и статусом 201 Created.
     */
    @PostMapping
    @Operation(summary = "Создать новый товар")
    public ResponseEntity<ProductDto> createProduct(@RequestBody @Valid ProductDto productDto) {
        Product product = productMapper.toEntity(productDto);
        Product savedProduct = productService.addProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productMapper.toDto(savedProduct));
    }

    /**
     * Обновление существующего товара.
     *
     * @param id         Идентификатор товара, который нужно обновить (из пути URL).
     * @param productDto Новые данные товара.
     * @return {@link ResponseEntity} с обновленным товаром и статусом 200 OK.
     * Возвращает 404 Not Found, если товар с указанным ID не найден.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Обновить товар")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable("id") Long id,
                                                    @RequestBody @Valid ProductDto productDto) {
        if (productService.getProductById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product productToUpdate = productMapper.toEntity(productDto);
        productToUpdate.setId(id);

        Product updatedProduct = productService.updateProduct(productToUpdate);
        return ResponseEntity.ok(productMapper.toDto(updatedProduct));
    }

    /**
     * Удаление товара по ID.
     *
     * @param id Идентификатор удаляемого товара.
     * @return {@link ResponseEntity} со статусом 204 No Content при успешном удалении.
     * Возвращает 404 Not Found, если товар не найден.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить товар")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        if (productService.getProductById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}