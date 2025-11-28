package web.servlet;

import exception.ProductRepositoryException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import web.util.JsonHelper;
import web.util.ValidationUtils;

import java.io.IOException;

/**
 * Базовый абстрактный сервлет, предоставляющий общую функциональность для всех контроллеров приложения.
 * <p>
 * Реализует паттерн Template Method (через переопределение {@link #service}) для централизованной
 * обработки исключений.
 * <p>
 * Предоставляет вспомогательные методы для:
 * <ul>
 * <li>Чтения и валидации JSON из запроса ({@link #readJson})</li>
 * <li>Записи объектов в JSON-ответ ({@link #sendJson})</li>
 * <li>Извлечения ID из пути URL ({@link #extractIdFromPath})</li>
 * </ul>
 */
public abstract class BaseServlet extends HttpServlet {

    /**
     * Читает JSON из тела запроса, десериализует его в объект указанного класса
     * и выполняет валидацию.
     *
     * @param req   HTTP-запрос.
     * @param clazz Класс DTO, в который нужно преобразовать JSON.
     * @param <T>   Тип DTO.
     * @return Валидный объект DTO.
     * @throws RuntimeException         Если произошла ошибка чтения или парсинга JSON.
     * @throws IllegalArgumentException Если объект не прошел валидацию (Hibernate Validator).
     */
    protected <T> T readJson(HttpServletRequest req, Class<T> clazz) {
        T dto = JsonHelper.read(req, clazz);
        ValidationUtils.validate(dto);
        return dto;
    }

    /**
     * Сериализует объект в JSON и записывает его в тело ответа с указанным HTTP-статусом.
     *
     * @param resp   HTTP-ответ.
     * @param data   Объект для сериализации.
     * @param status HTTP-статус ответа (например, 200, 201).
     */
    protected void sendJson(HttpServletResponse resp, Object data, int status) {
        resp.setStatus(status);
        JsonHelper.write(resp, data);
    }

    /**
     * Сериализует объект в JSON и записывает его в тело ответа со статусом 200 OK.
     * Перегруженный метод для удобства.
     *
     * @param resp HTTP-ответ.
     * @param data Объект для сериализации.
     */
    protected void sendJson(HttpServletResponse resp, Object data) {
        sendJson(resp, data, HttpServletResponse.SC_OK);
    }

    /**
     * Извлекает числовой идентификатор из пути запроса (PathInfo).
     * <p>
     * Ожидается формат пути {@code /.../{id}}. Метод берет часть пути после первого слэша
     * и пытается преобразовать её в {@code long}.
     *
     * @param req HTTP-запрос.
     * @return Извлеченный ID.
     * @throws IllegalArgumentException Если ID отсутствует в пути или не является числом.
     */
    protected long extractIdFromPath(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            throw new IllegalArgumentException("ID не указан в пути");
        }
        try {
            return Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат ID");
        }
    }

    /**
     * Переопределенный метод service для централизованной обработки исключений.
     * <p>
     * Оборачивает вызов стандартного {@code super.service(req, resp)} в блок try-catch.
     * Это позволяет перехватывать исключения, возникающие в методах {@code doGet}, {@code doPost} и т.д.,
     * и преобразовывать их в соответствующие HTTP-ответы с ошибками.
     *
     * @param req  HTTP-запрос.
     * @param resp HTTP-ответ.
     * @throws ServletException В случае ошибки сервлета.
     * @throws IOException      В случае ошибки ввода-вывода.
     */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (Exception e) {
            handleException(resp, e);
        }
    }

    /**
     * Обработчик исключений. Преобразует Java-исключения в HTTP-ошибки.
     *
     * @param resp HTTP-ответ.
     * @param e    Перехваченное исключение.
     * @throws IOException В случае ошибки отправки ответа.
     */
    private void handleException(HttpServletResponse resp, Exception e) throws IOException {
        e.printStackTrace();

        if (e instanceof IllegalArgumentException) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } else if (e instanceof ProductRepositoryException) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ошибка базы данных");
        } else {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера: " + e.getMessage());
        }
    }
}