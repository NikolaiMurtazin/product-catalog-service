package web.listener;

import exception.ApplicationInitializationException;
import factory.RepositoryFactory;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import repository.AuditRepository;
import repository.ProductRepository;
import repository.UserRepository;
import service.AuditServiceImpl;
import service.AuthServiceImpl;
import service.ProductService;
import service.ProductServiceImpl;
import util.LiquibaseRunner;
import web.util.ServiceRegistry;

/**
 * Слушатель жизненного цикла веб-приложения (Bootstrap).
 * <p>
 * Этот класс заменяет собой метод {@code main} из консольной версии.
 * Он выполняется контейнером сервлетов (Tomcat) один раз при старте приложения
 * и один раз при его остановке.
 * <p>
 * <b>Задачи при старте:</b>
 * <ol>
 * <li>Запуск миграций базы данных (Liquibase).</li>
 * <li>Инициализация слоя репозиториев (через {@link RepositoryFactory}).</li>
 * <li>Инициализация слоя сервисов и ручное внедрение зависимостей (DI).</li>
 * <li>Регистрация сервисов в {@link ServiceRegistry} для доступа из Аспектов.</li>
 * <li>Регистрация сервисов в {@link ServletContext} для доступа из Сервлетов.</li>
 * </ol>
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    /**
     * Метод, вызываемый при старте веб-приложения.
     * Выполняет всю необходимую инициализацию инфраструктуры и бизнес-логики.
     *
     * @param sce Событие инициализации контекста.
     * @throws ApplicationInitializationException Если произошла критическая ошибка,
     * из-за которой приложение не может продолжить работу (например, недоступна БД).
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== Инициализация приложения Marketplace (Web) ===");

        try {
            LiquibaseRunner.runMigrations();

            ProductRepository productRepo = RepositoryFactory.getProductRepository();
            UserRepository userRepo = RepositoryFactory.getUserRepository();
            AuditRepository auditRepo = RepositoryFactory.getAuditRepository();

            AuditServiceImpl auditService = new AuditServiceImpl(auditRepo);
            AuthServiceImpl authService = new AuthServiceImpl(userRepo, auditService);

            auditService.setAuthService(authService);

            ProductService productService = new ProductServiceImpl(productRepo, auditService);

            ServiceRegistry.setAuditService(auditService);
            ServiceRegistry.setAuthService(authService);
            ServiceRegistry.setProductService(productService);

            ServletContext ctx = sce.getServletContext();
            ctx.setAttribute("productService", productService);
            ctx.setAttribute("authService", authService);

            System.out.println("=== Приложение успешно запущено ===");

        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationInitializationException("Критическая ошибка при старте приложения", e);
        }
    }

    /**
     * Метод, вызываемый при остановке веб-приложения (например, при остановке сервера).
     * Используется для освобождения ресурсов (закрытия пулов соединений, потоков и т.д.).
     *
     * @param sce Событие уничтожения контекста.
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("=== Остановка приложения Marketplace ===");
    }
}