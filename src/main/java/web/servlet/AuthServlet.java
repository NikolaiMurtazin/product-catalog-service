package web.servlet;

import dto.UserDto;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mapper.UserMapper;
import model.User;
import service.AuthService;

import java.io.IOException;
import java.util.Optional;

/**
 * Сервлет для аутентификации и регистрации пользователей.
 * <p>
 * Наследуется от {@link BaseServlet} для использования общих утилитных методов.
 * <p>
 * Поддерживаемые эндпоинты (POST):
 * <ul>
 * <li>{@code /auth/login} - Вход в систему (создание сессии).</li>
 * <li>{@code /auth/register} - Регистрация нового пользователя.</li>
 * </ul>
 */
@WebServlet("/auth/*")
public class AuthServlet extends BaseServlet {

    /** Сервис бизнес-логики для работы с пользователями/аутентификацией. */
    private AuthService authService;

    /** Маппер для преобразования между сущностью User и DTO. */
    private final UserMapper userMapper = UserMapper.INSTANCE;

    /**
     * Инициализация сервлета.
     * <p>
     * Получает экземпляр {@link AuthService} из контекста сервлета.
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.authService = (AuthService) config.getServletContext().getAttribute("authService");
    }

    /**
     * Обрабатывает POST-запросы для регистрации и входа.
     * <p>
     * Маршрутизация выполняется на основе {@code pathInfo}:
     * <ul>
     * <li>{@code /register} -> {@link #handleRegister}</li>
     * <li>{@code /login} -> {@link #handleLogin}</li>
     * </ul>
     *
     * @param req  Входящий запрос.
     * @param resp Исходящий ответ.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if ("/register".equals(pathInfo)) {
            handleRegister(req, resp);
        } else if ("/login".equals(pathInfo)) {
            handleLogin(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Неизвестный эндпоинт авторизации");
        }
    }

    /**
     * Обработка запроса на регистрацию нового пользователя.
     * <p>
     * 1. Читает и валидирует {@link UserDto} из тела запроса (используя метод {@code readJson} из {@link BaseServlet}).
     * 2. Преобразует DTO в сущность {@link User}.
     * 3. Вызывает сервис для регистрации.
     * 4. Отправляет созданного пользователя обратно клиенту со статусом 201 Created.
     *
     * @param req  Запрос.
     * @param resp Ответ.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDto dto = readJson(req, UserDto.class);

        User userEntity = userMapper.toEntity(dto);

        User registeredUser = authService.register(userEntity);

        UserDto resultDto = userMapper.toDto(registeredUser);

        sendJson(resp, resultDto, HttpServletResponse.SC_CREATED);
    }

    /**
     * Обработка запроса на вход в систему (Логин).
     * <p>
     * 1. Читает данные для входа из JSON.
     * 2. Проверяет корректность логина и пароля через сервис.
     * 3. Если успешно: создает HTTP-сессию и сохраняет в нее пользователя, возвращает данные пользователя (200 OK).
     * 4. Если ошибка: возвращает 401 Unauthorized.
     *
     * @param req  Запрос.
     * @param resp Ответ.
     * @throws IOException В случае ошибок ввода-вывода.
     */
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDto dto = readJson(req, UserDto.class);

        if (dto.getUsername() == null || dto.getPassword() == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Username и password обязательны");
            return;
        }

        Optional<User> userOpt = authService.login(dto.getUsername(), dto.getPassword());

        if (userOpt.isPresent()) {
            HttpSession session = req.getSession(true);
            session.setAttribute("user", userOpt.get());

            UserDto resultDto = userMapper.toDto(userOpt.get());

            sendJson(resp, resultDto);
        } else {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Неверный логин или пароль");
        }
    }
}
