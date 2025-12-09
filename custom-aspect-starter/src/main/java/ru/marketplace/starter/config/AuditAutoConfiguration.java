package ru.marketplace.starter.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import ru.marketplace.aspects.AuditAspect;
import ru.marketplace.aspects.service.AuditActionService;

@AutoConfiguration
public class AuditAutoConfiguration {

    @Bean
    @ConditionalOnBean(AuditActionService.class)
    public AuditAspect auditAspect(AuditActionService auditActionService) {
        return new AuditAspect(auditActionService);
    }
}
