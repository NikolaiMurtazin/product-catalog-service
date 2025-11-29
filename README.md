# Product Catalog Service (Маркетплейс) - ДЗ 4

Веб-сервис (REST API) для управления каталогом товаров.
Построен на базе **Spring Framework** (Core, MVC, JDBC, AOP) и **PostgreSQL**.

Проект был мигрирован с "чистых" Jakarta Servlets (ДЗ-3) на полноценный стек **Spring Framework 6**.

---

## 🚀 Особенности и Реализованные Фичи (ДЗ-4)

* **Spring Framework (Миграция):**
    * **IoC & DI:** Полный отказ от ручного создания объектов. Все компоненты (`@Service`, `@Repository`, `@RestController`) управляются Spring Context.
    * **Spring MVC:** `DispatcherServlet` вместо `HttpServlet`. Контроллеры с аннотациями `@GetMapping`, `@PostMapping`.
    * **Spring JDBC:** Использование `JdbcTemplate` для безопасной и удобной работы с БД (вместо `PreparedStatement`).
    * **Spring AOP:** Аспекты переписаны под нативный Spring AOP (runtime proxy) вместо чистого AspectJ.

* **Web-слой (REST Controllers):**
    * Реализованы `ProductController` и `AuthController`.
    * Автоматическая сериализация JSON через `Jackson` (настроен в `WebConfig`).
    * Глобальная обработка ошибок через `@RestControllerAdvice` (`GlobalExceptionHandler`).
    * Валидация входящих DTO через `@Valid` (Hibernate Validator).

* **Документация API (Swagger):**
    * Подключен **SpringDoc OpenAPI**.
    * Автоматическая генерация документации и UI для тестирования эндпоинтов.
    * Доступен по адресу: `http://localhost:8080/product-catalog-service/swagger-ui.html` (после деплоя).

* **Конфигурация:**
    * **Java Config:** Полный отказ от XML и ручных загрузчиков свойств. Используются классы `@Configuration` (`AppConfig`, `WebConfig`).
    * **YAML:** Настройки приложения перенесены в `application.yml`.
    * **HikariCP:** Настроен производительный пул соединений с БД.

* **Тестирование:**
    * **Unit-тесты контроллеров:** Используется `MockMvc` в режиме `standaloneSetup` для изоляции веб-слоя.
    * **Интеграционные тесты:** Используется `SpringExtension` для запуска тестов в контексте Spring + `Testcontainers` для реальной БД.

---

## 🏛 Архитектура

Проект следует принципам Clean Architecture под управлением Spring:

* **`ru.marketplace.web.controller`**: REST-контроллеры.
* **`ru.marketplace.service`**: Бизнес-логика (`@Service`).
* **`ru.marketplace.repository`**: Доступ к данным (`@Repository`, `JdbcTemplate`).
* **`ru.marketplace.config`**: Конфигурация Spring Context (`AppConfig`, `WebConfig`, `AppInitializer`).
* **`ru.marketplace.aspects`**: Аспекты (`@Component`, `@Aspect`).
* **`ru.marketplace.model` / `dto`**: Модели данных.

---

## 🛠 Стек технологий

* **Java 17**
* **Spring Framework 6** (Context, WebMVC, JDBC, AOP, Test)
* **Maven**
* **PostgreSQL** (База данных)
* **Liquibase** (Миграции БД)
* **HikariCP** (Пул соединений)
* **Docker & Testcontainers** (Окружение и Тесты)
* **SpringDoc OpenAPI** (Swagger UI)
* **Jackson** (JSON)
* **Lombok**
* **JUnit 5 / Mockito / AssertJ**

---

## ⚙️ Требования к окружению

1.  **Java 17+**
2.  **Maven 3.8+**
3.  **Docker Desktop** (Обязательно должен быть **запущен**!)
4.  **Tomcat 10+** (Для локального запуска WAR, т.к. используется Jakarta EE 10)

---

## 🏃‍♂️ Сборка и Запуск

### 1. Сборка WAR-архива

Проект собирается в `.war` файл, готовый для деплоя в **Tomcat** (или любой другой Servlet-контейнер).

```bash
  mvn clean package
```

### 2. Запуск базы данных (в Docker)

Выполните в терминале из корневой папки проекта. Это нужно сделать **только один раз**.
*(Убедитесь, что Docker Desktop запущен)*

```bash
  docker-compose up -d 
```

Эта команда поднимет контейнер `postgres` с базой `marketplace_db` на порту `5433`.

### 3. Деплой в Tomcat

1. Скачайте и распакуйте Apache Tomcat 10.

2. Скопируйте .war файл в папку webapps.

3. Запустите Tomcat.

4. Swagger UI будет доступен по адресу: http://localhost:8080/product-catalog-service-1.0-SNAPSHOT/swagger-ui.html

---

## 🧪 Запуск Тестов

Для запуска тестов **не нужно** выполнять `docker-compose up`. Testcontainers **автоматически** поднимет отдельную 
временную базу данных.

*(Убедитесь, что Docker Desktop запущен)*

```bash
   mvn clean test
```