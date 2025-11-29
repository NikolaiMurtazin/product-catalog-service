package ru.marketplace.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Objects;

/**
 * Основной класс конфигурации Spring Context.
 * <p>
 * Заменяет собой XML-конфигурацию. Отвечает за:
 * <ul>
 * <li>Сканирование компонентов ({@link ComponentScan}) для поиска бинов (@Service, @Repository, @Component).</li>
 * <li>Настройку доступа к базе данных (DataSource, JdbcTemplate).</li>
 * <li>Настройку управления транзакциями ({@link EnableTransactionManagement}).</li>
 * <li>Включение поддержки Аспектов ({@link EnableAspectJAutoProxy}).</li>
 * <li>Запуск миграций базы данных (Liquibase).</li>
 * </ul>
 */
@Configuration
@ComponentScan("ru.marketplace")
@EnableAspectJAutoProxy
@EnableTransactionManagement
public class AppConfig {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.driver-class-name}")
    private String dbDriver;

    @Value("${spring.datasource.hikari.maximum-pool-size}")
    private int hikariMaxPoolSize;

    @Value("${spring.liquibase.change-log}")
    private String liquibaseChangeLog;

    @Value("${spring.liquibase.liquibase-schema}")
    private String liquibaseSchema;

    @Value("${spring.liquibase.default-schema}")
    private String defaultSchema;

    /**
     * Бин для загрузки конфигурации из YAML-файла.
     * <p>
     * В "чистом" Spring (без Boot) нет встроенной поддержки чтения {@code application.yml}
     * через {@code @PropertySource}. Этот метод настраивает {@link PropertySourcesPlaceholderConfigurer}
     * для работы с YAML, позволяя использовать аннотацию {@code @Value("${...}")}.
     *
     * @return Настроенный конфигурер свойств.
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer properties() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        configurer.setProperties(Objects.requireNonNull(yaml.getObject()));
        return configurer;
    }

    /**
     * Создает пул соединений с базой данных (HikariCP).
     * <p>
     * Это основной источник подключений для всего приложения.
     *
     * @return Настроенный {@link DataSource}.
     */
    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPassword);
        config.setDriverClassName(dbDriver);
        config.setMaximumPoolSize(hikariMaxPoolSize);
        return new HikariDataSource(config);
    }

    /**
     * Создает {@link JdbcTemplate} — основной инструмент Spring JDBC
     * для выполнения SQL-запросов.
     * <p>
     * Избавляет от необходимости вручную открывать/закрывать соединения
     * и обрабатывать {@code SQLException}.
     *
     * @param dataSource Источник данных.
     * @return Экземпляр JdbcTemplate.
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Создает менеджер транзакций.
     * <p>
     * Необходим для работы аннотации {@code @Transactional}. Позволяет
     * методам сервисов выполняться в рамках одной транзакции БД.
     *
     * @param dataSource Источник данных.
     * @return Менеджер транзакций для JDBC.
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * Настраивает и запускает миграции Liquibase.
     * <p>
     * Этот бин инициализируется при старте контекста Spring. Он автоматически:
     * 1. Подключается к БД.
     * 2. Проверяет текущее состояние схемы.
     * 3. Накатывает отсутствующие чейнджсеты из {@code db.changelog-master.xml}.
     *
     * @param dataSource Источник данных.
     * @return Настроенный объект SpringLiquibase.
     */
    @Bean
    public SpringLiquibase liquibase(DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog(liquibaseChangeLog);
        liquibase.setLiquibaseSchema(liquibaseSchema);
        liquibase.setChangeLogParameters(java.util.Map.of("liquibase.secureParsing", "false"));
        return liquibase;
    }
}