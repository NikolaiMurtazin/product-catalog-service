package ru.marketplace.aspects;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import ru.marketplace.aspects.annotation.Audit;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import ru.marketplace.aspects.service.AuditActionService;

import java.lang.reflect.Method;

@Aspect
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditActionService auditActionService;

    @Around("@annotation(ru.marketplace.aspects.annotation.Audit)")
    public Object auditAction(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Audit auditAnnotation = method.getAnnotation(Audit.class);

        if (auditAnnotation != null) {
            String action = auditAnnotation.action();
            auditActionService.log(action);
        }

        return result;
    }
}