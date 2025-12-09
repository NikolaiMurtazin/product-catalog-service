package ru.marketplace.repository;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import ru.marketplace.model.Role;
import ru.marketplace.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

/**
 * Реализация репозитория пользователей на основе Spring JDBC (JdbcTemplate).
 * <p>
 * Выполняет операции с таблицей {@code app_schema.users}.
 * Поддерживает поиск по имени пользователя и сохранение (вставка/обновление).
 */
@Repository
@RequiredArgsConstructor
public class JdbcUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String FIND_BY_USERNAME_SQL = """
            SELECT id, username, password_hash, role
            FROM app_schema.users
            WHERE username = ?
            """;

    private static final String INSERT_SQL = """
            INSERT INTO app_schema.users (username, password_hash, role)
            VALUES (?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE app_schema.users
            SET username = ?, password_hash = ?, role = ?
            WHERE id = ?
            """;

    /**
     * Маппер для преобразования строки {@link java.sql.ResultSet} в объект {@link User}.
     */
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(Role.valueOf(rs.getString("role")));
        return user;
    };

    /**
     * {@inheritDoc}
     * <p>
     * Выполняет SQL-запрос {@code SELECT ... WHERE username = ?}.
     *
     * @param username Имя пользователя для поиска.
     * @return {@link Optional} с найденным пользователем или пустой Optional,
     * если пользователь не найден.
     */
    @Override
    public Optional<User> findByUsername(@NonNull String username) {
        try {
            User user = jdbcTemplate.queryForObject(FIND_BY_USERNAME_SQL, userRowMapper, username);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Если ID пользователя равен {@code null}, выполняется вставка (INSERT).
     * Иначе выполняется обновление (UPDATE).
     */
    @Override
    public User save(@NonNull User user) {
        if (user.getId() == null) {
            return insert(user);
        } else {
            return update(user);
        }
    }

    /**
     * Вставляет нового пользователя и получает сгенерированный ID.
     */
    private User insert(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
            user.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        }
        return user;
    }

    /**
     * Обновляет существующего пользователя по ID.
     */
    private User update(User user) {
        jdbcTemplate.update(UPDATE_SQL,
                user.getUsername(),
                user.getPasswordHash(),
                user.getRole().name(),
                user.getId());
        return user;
    }
}