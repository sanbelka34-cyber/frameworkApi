package com.example.framework.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Модель ответа при создании пользователя.
 * <p>
 * Jackson автоматически сопоставляет поля JSON с полями класса.
 * Если в ответе появляются новые поля — добавьте их сюда, чтобы не потерять данные.
 */
@Data
// JsonIgnoreProperties позволяет игнорировать поля, которых нет в модели, чтобы ответы API не ломали тест.
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateUserResponse {
    // Сервер возвращает имя, чтобы подтвердить, что данные из запроса дошли без искажений.
    private String name;
    // Работа пользователя, должна совпадать с запросом.
    private String job;
    // Идентификатор, который генерирует сервер; обычно строковый, чтобы поддерживать UUID.
    private String id;

    // JsonProperty гарантирует, что поле "createdAt" из JSON попадет в свойство createdAt (регистр важен).
    @JsonProperty("createdAt")
    // Время создания записи, Jackson превращает ISO-строку в OffsetDateTime.
    private OffsetDateTime createdAt;
}

