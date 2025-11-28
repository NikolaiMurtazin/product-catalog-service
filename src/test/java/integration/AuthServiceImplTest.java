package integration;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import repository.AuditRepository;
import repository.JdbcAuditRepository;
import repository.JdbcUserRepository;
import repository.UserRepository;
import service.AuditServiceImpl;
import service.AuthServiceImpl;
import util.ConnectionManager;

import java.sql.SQLException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AuthServiceImplTest extends BaseIntegrationTest {

    private UserRepository userRepository;
    private AuditRepository auditRepository;
    private AuditServiceImpl auditService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userRepository = new JdbcUserRepository();
        auditRepository = new JdbcAuditRepository();
        auditService = new AuditServiceImpl(auditRepository);
        authService = new AuthServiceImpl(userRepository, auditService);
        auditService.setAuthService(authService);

        try (var conn = ConnectionManager.getConnection();
             var stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE app_schema.audit_log RESTART IDENTITY");
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось очистить audit_log перед тестом", e);
        }
    }

    @Test
    @DisplayName("Успешный вход пользователя")
    void login_ValidCredentials_ReturnsUser() {
        String username = "admin";
        String password = "admin123";

        Optional<User> result = authService.login(username, password);

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo(username);
        assertThat(authService.getCurrentUser()).isPresent();
    }

    @Test
    @DisplayName("Ошибка входа: пользователь не найден")
    void login_UserNotFound_ReturnsEmpty() {
        String username = "unknown";
        String password = "password";

        Optional<User> result = authService.login(username, password);

        assertThat(result).isNotPresent();
        assertThat(authService.getCurrentUser()).isNotPresent();
    }

    @Test
    @DisplayName("Ошибка входа: неверный пароль")
    void login_WrongPassword_ReturnsEmpty() {
        String username = "admin";
        String wrongPassword = "wrong_password";

        Optional<User> result = authService.login(username, wrongPassword);

        assertThat(result).isNotPresent();
        assertThat(authService.getCurrentUser()).isNotPresent();
    }

    @Test
    @DisplayName("Выход из системы")
    void logout_UserLoggedIn_ClearsSession() {
        authService.login("admin", "admin123");
        assertThat(authService.getCurrentUser()).isPresent();

        authService.logout();

        assertThat(authService.getCurrentUser()).isNotPresent();
    }

    @Test
    @DisplayName("Проверка прав администратора (True)")
    void isAdmin_AdminUser_ReturnsTrue() {
        authService.login("admin", "admin123");

        boolean result = authService.isAdmin();

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Проверка прав администратора (False для незалогиненного)")
    void isAdmin_NotLoggedIn_ReturnsFalse() {
        boolean result = authService.isAdmin();

        assertThat(result).isFalse();
    }
}