package com.example.framework.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Простая обертка над Jackson.
 * <p>
 * Джуну: такие утилиты помогают не дублировать try/catch в каждом месте, где нужно сериализовать объект.
 */
public final class JsonUtils {

    // ObjectMapper — основной класс Jackson, отвечает за превращение объектов в JSON и обратно.
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Превращает любой объект в строку JSON.
     * Если сериализация не удалась, бросаем понятное unchecked-исключение,
     * чтобы тест сразу упал и показал причину.
     */
    public static String toJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize object to JSON", e);
        }
    }
}

