package ru.devinvader.blogapp.extension;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для включения расширения управления базой данных в тестах.
 * Это расширение автоматически инициализирует и очищает базу данных
 * перед и после каждого теста.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(DatabaseTestExtensionImpl.class)
public @interface DatabaseTestExtension {
}