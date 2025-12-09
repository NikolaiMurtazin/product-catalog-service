package ru.marketplace.integration;

import org.springframework.beans.factory.annotation.Autowired;
import ru.marketplace.model.Role;
import ru.marketplace.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.marketplace.service.AuthService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AuthServiceImplTest extends BaseIntegrationTest {

    @Autowired
    private AuthService authService;

    @Test
    @DisplayName("Успешный вход пользователя (admin из Liquibase)")
    void login_ValidCredentials_ReturnsUser() {
        Optional<User> result = authService.login("admin", "admin123");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("admin");
        assertThat(authService.getCurrentUser()).isPresent();
        assertThat(authService.isAdmin()).isTrue();
    }

    @Test
    @DisplayName("Ошибка входа: неверный пароль")
    void login_WrongPassword_ReturnsEmpty() {
        Optional<User> result = authService.login("admin", "wrong_password");

        assertThat(result).isNotPresent();
    }

    @Test
    @DisplayName("Регистрация нового пользователя")
    void register_NewUser_Success() {
        String uniqueUsername = "test_user_" + System.currentTimeMillis();
        User newUser = new User(null, uniqueUsername, "pass", Role.USER);

        User registeredUser = authService.register(newUser);

        assertThat(registeredUser.getId()).isNotNull();

        Optional<User> loginResult = authService.login(uniqueUsername, "pass");
        assertThat(loginResult).isPresent();
    }

    @Test
    @DisplayName("Выход из системы")
    void logout_ShouldClearCurrentUser() {
        authService.login("admin", "admin123");
        assertThat(authService.getCurrentUser()).isPresent();

        authService.logout();

        assertThat(authService.getCurrentUser()).isNotPresent();
    }
}