package ru.marketplace.aspects;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.marketplace.aspects.annotation.Audit;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import ru.marketplace.service.AuditService;

/**
 * Аспект для автоматического аудита действий пользователя.
 * <p>
 * Перехватывает методы, помеченные аннотацией {@link Audit},
 * и записывает информацию о действии в лог через {@link AuditService}.
 */
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    /**
     * Pointcut (срез) для всех методов, помеченных аннотацией @Audit.
     * Определяем его один раз, чтобы не дублировать строку в аннотациях.
     */
    @Pointcut("@annotation(ru.marketplace.aspects.annotation.Audit)")
    public void auditMethods() {}

    /**
     * Совет, который выполняется при УСПЕШНОМ завершении метода.
     */
    @AfterReturning("auditMethods()")
    public void auditSuccess(JoinPoint joinPoint) {
        logAudit(joinPoint, "SUCCESS");
    }

    /**
     * Совет, который выполняется, если метод выбросил ИСКЛЮЧЕНИЕ.
     */
    @AfterThrowing(pointcut = "auditMethods()", throwing = "error")
    public void auditFailure(JoinPoint joinPoint, Throwable error) {
        logAudit(joinPoint, "FAILURE: " + error.getMessage());
    }

    /**
     * Вспомогательный метод, чтобы не дублировать код получения сервиса и аннотации.
     */
    private void logAudit(JoinPoint joinPoint, String statusSuffix) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Audit annotation = signature.getMethod().getAnnotation(Audit.class);

        if (annotation != null) {
            String action = annotation.action();
            auditService.logAction(action + " [" + statusSuffix + "]");
        }
    }
}