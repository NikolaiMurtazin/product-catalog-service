package web.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/**
 * Фильтр для установки кодировки символов (Character Encoding Filter).
 * <p>
 * Перехватывает <b>все</b> входящие запросы ({@code "/*"}) и принудительно устанавливает
 * кодировку UTF-8 для запроса и ответа. Это необходимо для корректной обработки
 * кириллицы и других не-ASCII символов, особенно при работе с JSON.
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

    /**
     * Устанавливает кодировку UTF-8 и передает запрос дальше по цепочке фильтров.
     *
     * @param request  Входящий запрос.
     * @param response Исходящий ответ.
     * @param chain    Цепочка фильтров.
     * @throws IOException      В случае ошибок ввода-вывода.
     * @throws ServletException В случае ошибок сервлета.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }
}
