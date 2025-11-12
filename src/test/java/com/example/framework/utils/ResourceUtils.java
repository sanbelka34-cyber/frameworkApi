package com.example.framework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Утилита для работы с ресурсами (файлы в classpath).
 * <p>
 * С её помощью мы читаем JSON-файлы для WireMock или схемы.
 */
public final class ResourceUtils {

    private ResourceUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Считывает файл из ресурсов и возвращает его содержимое строкой.
     *
     * @param resourcePath путь относительно папки resources (без ведущего слеша)
     */
    public static String readResourceAsString(String resourcePath) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            // Стандартная кодировка UTF-8 подходит для JSON/YAML, поэтому явно задаем её.
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read resource: " + resourcePath, e);
        }
    }
}

