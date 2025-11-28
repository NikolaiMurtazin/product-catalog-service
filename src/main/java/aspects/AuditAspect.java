package aspects;

import aspects.annotation.Audit;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import service.AuditService;
import web.util.ServiceRegistry;

/**
 * Аспект для автоматического аудита действий пользователя.
 * <p>
 * Перехватывает методы, помеченные аннотацией {@link Audit},
 * и записывает информацию о действии в лог через {@link AuditService}.
 */
@Aspect
public class AuditAspect {

    /**
     * Pointcut (срез) для всех методов, помеченных аннотацией @Audit.
     * Определяем его один раз, чтобы не дублировать строку в аннотациях.
     */
    @Pointcut("@annotation(aspects.annotation.Audit)")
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
     * Это и есть "встроенная возможность AspectJ", о которой говорил ревьюер.
     *
     * @param error Исключение, которое выбросил метод (можно залогировать его message).
     */
    @AfterThrowing(pointcut = "auditMethods()", throwing = "error")
    public void auditFailure(JoinPoint joinPoint, Throwable error) {
        String status = "FAILURE: " + error.getMessage();
        logAudit(joinPoint, status);
    }

    /**
     * Вспомогательный метод, чтобы не дублировать код получения сервиса и аннотации.
     */
    private void logAudit(JoinPoint joinPoint, String statusSuffix) {
        AuditService auditService = ServiceRegistry.getAuditService();
        if (auditService == null) {
            return;
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Audit annotation = signature.getMethod().getAnnotation(Audit.class);

        if (annotation != null) {
            String action = annotation.action();
            auditService.logAction(action + " [" + statusSuffix + "]");
        }
    }
}