package com.example.framework.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Модель ответа при получении пользователя.
 * <p>
 * Аннотация {@link JsonIgnoreProperties} позволяет игнорировать новые поля,
 * чтобы тесты не падали при расширении API.
 */
@Data
// Игнорируем незнакомые ключи, чтобы модель оставалась устойчивой при расширении API.
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    @JsonProperty("data")
    // Основная часть ответа: сама сущность пользователя.
    private UserData data;

    @JsonProperty("support")
    // Дополнительная служебная информация, которую возвращает внешний сервис.
    private Support support;

    @Data
    // Отдельный JsonIgnoreProperties для вложенной структуры: действуют те же правила игнорирования.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UserData {
        /**
         * Вложенный объект пользователя.
         * Обратите внимание на {@link JsonProperty} — с их помощью мапим snake_case в camelCase.
         */
        private int id;
        // Электронная почта пользователя; может использоваться для валидации формата.
        private String email;

        @JsonProperty("first_name")
        // Преобразуем snake_case -> camelCase, чтобы работать с полем как с обычным Java-именем.
        private String firstName;

        @JsonProperty("last_name")
        private String lastName;

        // Ссылка на аватар; хранится как строка, потому что нам важен только факт наличия.
        private String avatar;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Support {
        // URL с дополнительной информацией, возвращаемый внешним API.
        private String url;
        // Текст подсказки/сообщения, который сервис добавляет к ответу.
        private String text;
    }
}

