package ru.marketplace.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Конфигурация веб-слоя Spring MVC.
 * <p>
 * Аннотация {@link EnableWebMvc} включает поддержку MVC (аналог <mvc:annotation-driven> в XML).
 * Этот класс позволяет настроить конвертеры сообщений, перехватчики, CORS и другие веб-настройки.
 */
@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    /**
     * Настраивает конвертеры сообщений для обработки HTTP-запросов и ответов.
     * <p>
     * Здесь мы подменяем стандартный ObjectMapper на свой, чтобы:
     * 1. Включить поддержку Java 8 Date/Time ({@link JavaTimeModule}).
     * 2. Отключить сериализацию дат как timestamp'ов (использовать ISO-8601).
     * <p>
     * Это заменяет функционал, который ранее выполнял {@code JsonHelper}.
     *
     * @param converters Список конвертеров, в который мы добавляем наш настроенный Jackson-конвертер.
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        ObjectMapper mapper = new ObjectMapper();

        mapper.registerModule(new JavaTimeModule());

        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        converters.add(new MappingJackson2HttpMessageConverter(mapper));
    }
}