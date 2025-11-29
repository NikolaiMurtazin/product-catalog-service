package ru.marketplace.exception;

import ru.marketplace.repository.UserRepository;

/**
 * Не-проверяемое (unchecked) исключение,
 * сигнализирующее об ошибке при доступе к данным в
 * {@link UserRepository}.
 * <p>
 * Является оберткой для {@link java.sql.SQLException}.
 */
public class UserRepositoryException extends RuntimeException {

    /**
     * Конструктор с сообщением и оригинальной причиной (Exception).
     *
     * @param message Описание ошибки
     * @param cause   Оригинальное исключение (например, SQLException)
     */
    public UserRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}