package ru.marketplace.aspects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.marketplace.aspects.annotation.Loggable;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * Аспект для технического логирования времени выполнения методов.
 * <p>
 * Перехватывает методы, помеченные аннотацией {@link Loggable},
 * измеряет время их выполнения (в миллисекундах) и выводит результат в консоль.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Совет (Advice) типа Around, который оборачивает выполнение целевого метода.
     * <p>
     * Выполняет замер времени до и после вызова {@code joinPoint.proceed()},
     * а затем возвращает результат выполнения метода.
     *
     * @param joinPoint Точка соединения, позволяющая управлять выполнением метода.
     * @return Результат выполнения перехваченного метода.
     * @throws Throwable Если перехваченный метод выбросит исключение.
     */
    @Around("@annotation(ru.marketplace.aspects.annotation.Loggable)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object proceed = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - start;

        log.info("[LOG] Метод {} выполнен за {} мс", joinPoint.getSignature(), executionTime);

        return proceed;
    }
}