package ru.marketplace.repository;

import lombok.RequiredArgsConstructor;
import ru.marketplace.model.Product;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.marketplace.service.dto.SearchCriteria;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Реализация репозитория товаров на основе Spring JDBC (JdbcTemplate).
 * <p>
 * Выполняет операции с таблицей {@code app_schema.products}.
 * Поддерживает CRUD-операции и динамический поиск по критериям.
 */
@Repository
@RequiredArgsConstructor
public class JdbcProductRepository implements ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String INSERT_SQL = """
            INSERT INTO app_schema.products (name, category, brand, price, stock)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE app_schema.products
            SET name = ?, category = ?, brand = ?, price = ?, stock = ?
            WHERE id = ?
            """;

    private static final String SELECT_ALL_SQL = "SELECT * FROM app_schema.products";

    private static final String FIND_BY_ID_SQL = SELECT_ALL_SQL + " WHERE id = ?";

    private static final String FIND_ALL_ORDERED_SQL = SELECT_ALL_SQL + " ORDER BY name";

    private static final String DELETE_SQL = "DELETE FROM app_schema.products WHERE id = ?";

    /**
     * Маппер для преобразования строки {@link java.sql.ResultSet} в объект {@link Product}.
     */
    private final RowMapper<Product> productRowMapper = (rs, rowNum) -> {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setCategory(rs.getString("category"));
        product.setBrand(rs.getString("brand"));
        product.setPrice(rs.getDouble("price"));
        product.setStock(rs.getInt("stock"));
        return product;
    };

    /**
     * {@inheritDoc}
     * <p>
     * Если ID товара равен {@code null}, выполняется вставка (INSERT).
     * Иначе выполняется обновление (UPDATE).
     */
    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            return insert(product);
        } else {
            return update(product);
        }
    }

    /**
     * Вставляет новый товар и получает сгенерированный ID.
     */
    private Product insert(Product product) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setString(3, product.getBrand());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getStock());
            return ps;
        }, keyHolder);

        if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
            product.setId(((Number) keyHolder.getKeys().get("id")).longValue());
        }
        return product;
    }

    /**
     * Обновляет существующий товар по ID.
     */
    private Product update(Product product) {
        jdbcTemplate.update(UPDATE_SQL,
                product.getName(),
                product.getCategory(),
                product.getBrand(),
                product.getPrice(),
                product.getStock(),
                product.getId());
        return product;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Product> findById(long id) {
        try {
            Product product = jdbcTemplate.queryForObject(FIND_BY_ID_SQL, productRowMapper, id);
            return Optional.ofNullable(product);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Product> findAll() {
        return jdbcTemplate.query(FIND_ALL_ORDERED_SQL, productRowMapper);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(long id) {
        jdbcTemplate.update(DELETE_SQL, id);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Строит динамический SQL-запрос на основе непустых полей в {@link SearchCriteria}.
     * Использует {@code ILIKE} для регистронезависимого поиска строк.
     */
    @Override
    public List<Product> search(SearchCriteria criteria) {
        StringBuilder sql = new StringBuilder(SELECT_ALL_SQL).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (criteria.category() != null) {
            sql.append(" AND category ILIKE ?");
            params.add(criteria.category());
        }
        if (criteria.brand() != null) {
            sql.append(" AND brand ILIKE ?");
            params.add(criteria.brand());
        }
        if (criteria.minPrice() != null) {
            sql.append(" AND price >= ?");
            params.add(criteria.minPrice());
        }
        if (criteria.maxPrice() != null) {
            sql.append(" AND price <= ?");
            params.add(criteria.maxPrice());
        }

        sql.append(" ORDER BY name");

        return jdbcTemplate.query(sql.toString(), productRowMapper, params.toArray());
    }
}