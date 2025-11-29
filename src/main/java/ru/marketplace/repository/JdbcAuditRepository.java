package ru.marketplace.repository;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Реализация репозитория аудита на основе Spring JDBC (JdbcTemplate).
 * <p>
 * Выполняет операции с таблицей {@code app_schema.audit_log}.
 * Аннотация {@link Repository} указывает Spring, что этот класс является компонентом доступа к данным
 * и включает автоматическую трансляцию исключений SQL в {@link org.springframework.dao.DataAccessException}.
 */
@Repository
@RequiredArgsConstructor
public class JdbcAuditRepository implements AuditRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String SAVE_SQL = """
            INSERT INTO app_schema.audit_log (event_log)
            VALUES (?)
            """;

    private static final String FIND_ALL_SQL = """
            SELECT event_log
            FROM app_schema.audit_log
            ORDER BY id
            """;

    /**
     * {@inheritDoc}
     * <p>
     * Использует {@link JdbcTemplate#update(String, Object...)} для выполнения INSERT запроса.
     *
     * @param event Текст события для записи (не может быть null).
     */
    @Override
    public void save(@NonNull String event) {
        jdbcTemplate.update(SAVE_SQL, event);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Использует {@link JdbcTemplate#queryForList} для получения списка строк.
     */
    @Override
    public List<String> findAll() {
        return jdbcTemplate.queryForList(FIND_ALL_SQL, String.class);
    }
}