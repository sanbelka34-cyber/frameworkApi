package com.example.framework.models.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель тела запроса для создания пользователя.
 * <p>
 * Lombok генерирует геттеры/сеттеры/билдер, поэтому код остаётся компактным.
 * Важно: названия полей должны совпадать с именами JSON-полей, которые ожидает API.
 */
@Data
// @Builder подключает шаблон "строитель": удобно создавать объект по цепочке, особенно в тестах.
@Builder
// Пустой конструктор нужен Jackson / фреймворкам сериализации.
@NoArgsConstructor
// Полный конструктор полезен для ручного создания объекта без билдера.
@AllArgsConstructor
public class CreateUserRequest {
    // Имя пользователя, которое сервер сохранит; используем строку, потому что API принимает текст.
    private String name;
    // Должность пользователя, помогает проверить, что backend обрабатывает произвольные значения.
    private String job;
}

