package ru.marketplace.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Глобальный обработчик исключений (Global Exception Handler).
 * <p>
 * Перехватывает исключения, возникающие в контроллерах (REST Controllers),
 * и преобразует их в понятные HTTP-ответы (ResponseEntity).
 * Использует аннотацию {@link RestControllerAdvice}, чтобы применяться ко всем контроллерам приложения.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Обрабатывает исключения валидации.
     * <p>
     * Возникает, когда аргумент контроллера, помеченный аннотацией {@code @Valid},
     * не проходит проверку ограничений (например, {@code @NotNull}, {@code @Size}).
     *
     * @param ex Исключение, содержащее результаты валидации и список ошибок.
     * @return {@link ResponseEntity} со статусом 400 (Bad Request) и телом,
     * содержащим карту ошибок, где ключ — имя поля, а значение — сообщение об ошибке.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Ошибка валидации входных данных: {}", errors);

        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * Обрабатывает кастомные исключения уровня репозитория.
     * <p>
     * Перехватывает {@link ProductRepositoryException}, которые обычно оборачивают
     * низкоуровневые ошибки базы данных (например, {@code SQLException}).
     *
     * @param ex Исключение, возникшее при взаимодействии с базой данных.
     * @return {@link ResponseEntity} со статусом 500 (Internal Server Error) и сообщением об ошибке.
     */
    @ExceptionHandler(ProductRepositoryException.class)
    public ResponseEntity<String> handleDbException(ProductRepositoryException ex) {
        log.error("Ошибка на уровне базы данных", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Ошибка базы данных: " + ex.getMessage());
    }

    /**
     * Обрабатывает все остальные непредвиденные исключения (`Exception`).
     * <p>
     * Выступает в роли "последнего рубежа" (fallback) для любых ошибок,
     * которые не были обработаны специфичными методами выше.
     *
     * @param ex Перехваченное исключение.
     * @return {@link ResponseEntity} со статусом 500 (Internal Server Error) и общим сообщением об ошибке.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        log.error("Непредвиденная ошибка сервера", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Внутренняя ошибка сервера: " + ex.getMessage());
    }
}