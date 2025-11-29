package ru.marketplace.controller;

import ru.marketplace.dto.UserDto;
import ru.marketplace.mapper.UserMapper;
import ru.marketplace.model.User;
import ru.marketplace.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * REST-контроллер для аутентификации и регистрации пользователей.
 * <p>
 * Предоставляет эндпоинты для создания новых учетных записей и входа в систему.
 * Использует сессионную аутентификацию (сохраняет пользователя в {@link HttpSession}).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Авторизация и регистрация")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    /**
     * Регистрация нового пользователя.
     * <p>
     * Принимает данные пользователя, валидирует их, сохраняет в базе данных
     * и возвращает созданный объект (без пароля).
     *
     * @param userDto DTO с данными для регистрации (username, password, role).
     * Должен пройти валидацию ({@code @Valid}).
     * @return {@link ResponseEntity} с созданным {@link UserDto} и статусом 201 (Created).
     */
    @PostMapping("/register")
    @Operation(summary = "Регистрация нового пользователя")
    public ResponseEntity<UserDto> register(@RequestBody @Valid UserDto userDto) {
        User userEntity = userMapper.toEntity(userDto);
        User registeredUser = authService.register(userEntity);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMapper.toDto(registeredUser));
    }

    /**
     * Вход пользователя в систему (Логин).
     * <p>
     * Проверяет наличие пользователя и корректность пароля.
     * При успехе создает HTTP-сессию и сохраняет в нее объект пользователя.
     *
     * @param userDto DTO с данными для входа (username, password).
     * @param session Текущая HTTP-сессия (используется для сохранения контекста безопасности).
     * @return {@link ResponseEntity} с {@link UserDto} и статусом 200 (OK) при успехе,
     * 400 (Bad Request) если данные неполные,
     * или 401 (Unauthorized) при неверных учетных данных.
     */
    @PostMapping("/login")
    @Operation(summary = "Вход в систему")
    public ResponseEntity<UserDto> login(@RequestBody UserDto userDto, HttpSession session) {
        if (userDto.getUsername() == null || userDto.getPassword() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<User> userOpt = authService.login(userDto.getUsername(), userDto.getPassword());

        if (userOpt.isPresent()) {
            session.setAttribute("user", userOpt.get());
            return ResponseEntity.ok(userMapper.toDto(userOpt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}