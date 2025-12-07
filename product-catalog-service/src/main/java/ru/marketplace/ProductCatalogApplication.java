package ru.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import ru.marketplace.starter.annotation.EnableLogging;

/**
 * Точка входа в приложение Product Catalog Service.
 * <p>
 * Аннотация {@link SpringBootApplication} является мета-аннотацией, которая включает:
 * <ul>
 * <li>{@code @Configuration}: Помечает класс как источник определений бинов.</li>
 * <li>{@code @EnableAutoConfiguration}: Включает механизм автоматической настройки Spring Boot
 * на основе зависимостей (JDBC, Web, Jackson и т.д.).</li>
 * <li>{@code @ComponentScan}: Включает автоматическое сканирование компонентов
 * в пакете {@code ru.marketplace} и его подпакетах.</li>
 * </ul>
 */
@SpringBootApplication
@EnableLogging
public class ProductCatalogApplication {

    /**
     * Главный метод запуска приложения.
     * Инициализирует и запускает Spring Application Context.
     *
     * @param args Аргументы командной строки (могут использоваться для переопределения настроек).
     */
    public static void main(String[] args) {
        SpringApplication.run(ProductCatalogApplication.class, args);
    }
}
