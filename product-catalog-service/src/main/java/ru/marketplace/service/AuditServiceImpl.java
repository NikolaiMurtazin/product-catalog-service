package ru.marketplace.service;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.marketplace.aspects.service.AuditActionService;
import ru.marketplace.model.User;
import ru.marketplace.repository.AuditRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Реализация сервиса аудита.
 * Этот сервис ЗАВИСИТ от AuthService, чтобы знать,
 * какой пользователь выполнил действие.
 */

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService, AuditActionService {

    /**
     * Репозиторий для сохранения записей аудита.
     */
    private final AuditRepository auditRepository;

    /**
     * Сервис аутентификации.
     */
    @Setter
    private AuthService authService;

    /**
     * Форматтер для отметки времени в логах аудита.
     */
    private static final DateTimeFormatter AUDIT_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Имя пользователя по умолчанию для системных событий аудита.
     */
    private static final String DEFAULT_AUDIT_USERNAME = "SYSTEM";

    @Override
    @Transactional
    public void log(String action) {
        logAction(action); // Просто перенаправляем в твой существующий метод
    }

    /**
     * {@inheritDoc}
     * <p>
     * Формирует запись лога, включающую отметку времени,
     * имя текущего пользователя (полученное из {@link AuthService})
     * и описание действия.
     */
    @Override
    public void logAction(String action) {
        String username = DEFAULT_AUDIT_USERNAME;

        if (authService != null) {
            Optional<User> userOpt = authService.getCurrentUser();
            if (userOpt.isPresent()) {
                username = userOpt.get().getUsername();
            }
        }

        String timestamp = LocalDateTime.now().format(AUDIT_TIMESTAMP_FORMATTER);
        String logEntry = String.format("[%s] User: [%s] - Action: [%s]",
                timestamp, username, action);

        auditRepository.save(logEntry);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Прямой вызов метода {@code findAll()} из репозитория.
     */
    @Override
    public List<String> getAuditHistory() {
        return auditRepository.findAll();
    }
}