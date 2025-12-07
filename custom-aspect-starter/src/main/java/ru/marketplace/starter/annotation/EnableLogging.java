package ru.marketplace.starter.annotation;

import org.springframework.context.annotation.Import;
import ru.marketplace.starter.config.LoggingConfig;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import(LoggingConfig.class)
public @interface EnableLogging {
}