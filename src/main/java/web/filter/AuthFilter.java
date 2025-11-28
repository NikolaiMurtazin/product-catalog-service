package web.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Фильтр безопасности (Security Filter).
 * <p>
 * Перехватывает все запросы к {@code /products/*} и реализует простую ролевую модель:
 * <ul>
 * <li><b>GET-запросы:</b> Разрешены всем (публичный доступ).</li>
 * <li><b>Остальные (POST, PUT, DELETE):</b> Разрешены только авторизованным пользователям.</li>
 * </ul>
 * Проверка авторизации осуществляется через наличие атрибута {@code "user"} в {@link HttpSession}.
 */
@WebFilter("/products/*")
public class AuthFilter implements Filter {

    /**
     * Основной метод фильтрации.
     *
     * @param request  Входящий запрос.
     * @param response Исходящий ответ.
     * @param chain    Цепочка фильтров для передачи управления дальше.
     * @throws IOException      В случае ошибок ввода-вывода.
     * @throws ServletException В случае ошибок сервлета.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String method = req.getMethod();

        if ("GET".equalsIgnoreCase(method)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response);
        } else {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Необходима авторизация");
        }
    }
}