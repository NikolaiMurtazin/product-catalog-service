package web.servlet;

import dto.ProductDto;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mapper.ProductMapper;
import model.Product;
import service.ProductService;
import service.dto.SearchCriteria;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Сервлет для управления товарами (REST Controller).
 * <p>
 * Обрабатывает HTTP-запросы по путям {@code /products} и {@code /products/*}.
 * Наследуется от {@link BaseServlet} для использования общей логики обработки JSON и ошибок.
 * <p>
 * Поддерживает операции CRUD:
 * <ul>
 * <li><b>GET</b> - Получение списка товаров (с фильтрацией) или одного товара по ID.</li>
 * <li><b>POST</b> - Создание нового товара.</li>
 * <li><b>PUT</b> - Обновление существующего товара.</li>
 * <li><b>DELETE</b> - Удаление товара.</li>
 * </ul>
 * Обмен данными происходит в формате JSON.
 */
@WebServlet("/products/*")
public class ProductServlet extends BaseServlet {

    /** Сервис бизнес-логики для работы с товарами. */
    private ProductService productService;

    /** Маппер для преобразования между сущностями и DTO. */
    private final ProductMapper productMapper = ProductMapper.INSTANCE;

    /**
     * Инициализация сервлета.
     * <p>
     * Извлекает {@link ProductService} из атрибутов контекста сервлета,
     * куда он был помещен при старте приложения (в {@code AppContextListener}).
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.productService = (ProductService) config.getServletContext().getAttribute("productService");
    }

    /**
     * Обрабатывает GET-запросы.
     * <p>
     * Сценарии:
     * <ol>
     * <li>{@code /products/{id}} - Возвращает товар по ID. Если не найден - 404.</li>
     * <li>{@code /products} - Возвращает список всех товаров.</li>
     * <li>{@code /products?param=...} - Возвращает список товаров, отфильтрованный по параметрам
     * ({@code category}, {@code brand}, {@code minPrice}, {@code maxPrice}).</li>
     * </ol>
     *
     * @param req  Объект запроса.
     * @param resp Объект ответа.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo != null && !pathInfo.equals("/")) {
            long id = extractIdFromPath(req);
            Optional<Product> productOpt = productService.getProductById(id);

            if (productOpt.isPresent()) {
                sendJson(resp, productMapper.toDto(productOpt.get()));
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Товар не найден");
            }
            return;
        }

        String category = req.getParameter("category");
        String brand = req.getParameter("brand");
        Double minPrice = parseDouble(req.getParameter("minPrice"));
        Double maxPrice = parseDouble(req.getParameter("maxPrice"));

        List<Product> products;
        if (category != null || brand != null || minPrice != null || maxPrice != null) {
            SearchCriteria criteria = new SearchCriteria(category, brand, minPrice, maxPrice);
            products = productService.searchProducts(criteria);
        } else {
            products = productService.getAllProducts();
        }

        sendJson(resp, productMapper.toDtoList(products));
    }

    /**
     * Обрабатывает POST-запросы для создания нового товара.
     * <p>
     * Ожидает JSON-объект {@link ProductDto} в теле запроса.
     * Выполняет валидацию данных (через {@code readJson}).
     * В случае успеха возвращает созданный товар и статус 201 Created.
     *
     * @param req  Объект запроса.
     * @param resp Объект ответа.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ProductDto dto = readJson(req, ProductDto.class);

        Product product = productMapper.toEntity(dto);
        Product savedProduct = productService.addProduct(product);

        sendJson(resp, productMapper.toDto(savedProduct), HttpServletResponse.SC_CREATED);
    }

    /**
     * Обрабатывает PUT-запросы для обновления товара.
     * <p>
     * Ожидает ID товара в пути ({@code /products/{id}}) и JSON с новыми данными в теле.
     * Если товар не найден - возвращает 404.
     *
     * @param req  Объект запроса.
     * @param resp Объект ответа.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long id = extractIdFromPath(req);

        if (productService.getProductById(id).isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Товар не найден");
            return;
        }

        ProductDto dto = readJson(req, ProductDto.class);
        Product productToUpdate = productMapper.toEntity(dto);
        productToUpdate.setId(id);

        Product updatedProduct = productService.updateProduct(productToUpdate);
        sendJson(resp, productMapper.toDto(updatedProduct));
    }

    /**
     * Обрабатывает DELETE-запросы для удаления товара.
     * <p>
     * Ожидает ID товара в пути ({@code /products/{id}}).
     * В случае успеха возвращает 204 No Content.
     *
     * @param req  Объект запроса.
     * @param resp Объект ответа.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long id = extractIdFromPath(req);

        if (productService.getProductById(id).isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Товар не найден");
            return;
        }

        productService.deleteProduct(id);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    /**
     * Вспомогательный метод для безопасного парсинга строкового параметра в Double.
     *
     * @param param Строковое значение параметра.
     * @return Double или null, если параметр пуст/null.
     * @throws IllegalArgumentException если формат числа неверен.
     */
    private Double parseDouble(String param) {
        if (param == null || param.isBlank()) return null;
        try {
            return Double.parseDouble(param);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат числа: " + param);
        }
    }
}