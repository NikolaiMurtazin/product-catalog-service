package integration;

import model.Role;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.AuditRepository;
import repository.JdbcAuditRepository;
import service.AuditServiceImpl;
import service.AuthService;
import util.ConnectionManager;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditServiceImplTest extends BaseIntegrationTest {

    private AuditRepository auditRepository;

    @Mock
    private AuthService authService;

    private AuditServiceImpl auditService;

    @BeforeEach
    void setUp() {
        auditRepository = new JdbcAuditRepository();
        auditService = new AuditServiceImpl(auditRepository);
        auditService.setAuthService(authService);

        try (var conn = ConnectionManager.getConnection();
             var stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE app_schema.audit_log RESTART IDENTITY");
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось очистить audit_log перед тестом", e);
        }
    }

    @Test
    @DisplayName("Логирование действия авторизованного администратора")
    void logAction_UserLoggedIn_LogSavedWithUsername() {
        User adminUser = new User(1L, "admin", "admin123", Role.ADMIN);
        when(authService.getCurrentUser()).thenReturn(Optional.of(adminUser));

        auditService.logAction("TEST_ACTION");

        List<String> logs = auditRepository.findAll();
        assertThat(logs)
                .hasSize(1)
                .first().asString()
                .contains("User: [admin]", "Action: [TEST_ACTION]");
    }

    @Test
    @DisplayName("Логирование действия неавторизованного пользователя (SYSTEM)")
    void logAction_UserNotLoggedIn_LogSavedAsSystem() {
        when(authService.getCurrentUser()).thenReturn(Optional.empty());

        auditService.logAction("TEST_ACTION");

        List<String> logs = auditRepository.findAll();
        assertThat(logs)
                .hasSize(1)
                .first().asString()
                .contains("User: [SYSTEM]", "Action: [TEST_ACTION]");
    }

    @Test
    @DisplayName("Логирование при отсутствии AuthService (SYSTEM)")
    void logAction_AuthServiceNull_LogSavedAsSystem() {
        AuditServiceImpl freshAuditService = new AuditServiceImpl(auditRepository);

        freshAuditService.logAction("BOOTSTRAP_ACTION");

        List<String> logs = auditRepository.findAll();
        assertThat(logs)
                .hasSize(1)
                .first().asString()
                .contains("User: [SYSTEM]", "Action: [BOOTSTRAP_ACTION]");
    }

    @Test
    @DisplayName("Получение истории аудита")
    void getAuditHistory_LogsExist_ReturnsAllLogs() {
        auditRepository.save("Event 1");
        auditRepository.save("Event 2");
        List<String> expectedHistory = List.of("Event 1", "Event 2");

        List<String> actualHistory = auditService.getAuditHistory();

        assertThat(actualHistory).isEqualTo(expectedHistory);
    }
}