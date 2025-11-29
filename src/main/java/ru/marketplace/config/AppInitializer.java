package ru.marketplace.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Инициализатор веб-приложения (Java-конфигурация вместо web.xml).
 * <p>
 * Этот класс автоматически обнаруживается контейнером сервлетов (Tomcat) при старте
 * и используется для настройки <b>DispatcherServlet</b> — центрального компонента Spring MVC.
 */
public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /**
     * Определяет конфигурационные классы для "корневого" контекста приложения (Root ApplicationContext).
     * <p>
     * Здесь обычно настраиваются бины, общие для всего приложения:
     * базы данных, сервисы, репозитории, аспекты, безопасность.
     *
     * @return Массив классов конфигурации (в нашем случае {@link AppConfig}).
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{AppConfig.class};
    }

    /**
     * Определяет конфигурационные классы для контекста сервлета (Servlet ApplicationContext).
     * <p>
     * Здесь настраиваются бины, специфичные для веб-слоя:
     * контроллеры, ViewResolvers, конвертеры сообщений.
     *
     * @return Массив классов конфигурации (в нашем случае {@link WebConfig}).
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    /**
     * Определяет URL-шаблоны, которые будет обрабатывать DispatcherServlet.
     *
     * @return Массив путей. Значение {@code "/"} означает, что Spring MVC
     * будет обрабатывать все входящие запросы к приложению.
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
}