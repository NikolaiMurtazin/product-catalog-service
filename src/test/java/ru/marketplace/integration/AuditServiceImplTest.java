package ru.marketplace.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.marketplace.repository.AuditRepository;
import ru.marketplace.service.AuditService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuditServiceImplTest extends BaseIntegrationTest {

    @Autowired
    private AuditService auditService;

    @Autowired
    private AuditRepository auditRepository;

    @Test
    @DisplayName("Должен сохранять события в БД")
    void logAction_ShouldSaveToDb() {
        auditService.logAction("TEST_EVENT");

        List<String> logs = auditRepository.findAll();

        assertThat(logs).anyMatch(log -> log.contains("TEST_EVENT"));
    }

    @Test
    @DisplayName("Должен возвращать историю событий")
    void getAuditHistory_ShouldReturnLogs() {
        auditRepository.save("HISTORY_EVENT");

        List<String> history = auditService.getAuditHistory();

        assertThat(history).anyMatch(log -> log.equals("HISTORY_EVENT"));
    }
}