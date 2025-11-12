package com.example.framework.services;

import com.example.framework.clients.UserApiClient;
import com.example.framework.models.request.CreateUserRequest;
import com.example.framework.models.response.CreateUserResponse;
import com.example.framework.models.response.UserResponse;
import io.restassured.response.ValidatableResponse;

/**
 * Сервисный слой — прослойка между тестом и "сырым" HTTP-клиентом.
 * <p>
 * Здесь можно описывать бизнес-операции, комбинируя несколько запросов.
 * В тестах это помогает скрыть детали REST и оставлять только сценарий.
 */
public class UserService {

    // Инкапсулируем клиент, чтобы при необходимости подменить его в тестах или использовать моки.
    private final UserApiClient userApiClient;

    public UserService() {
        // Конструктор по умолчанию создает настоящий клиент; удобно для продакшен-тестов.
        this(new UserApiClient());
    }

    public UserService(UserApiClient userApiClient) {
        // Через конструктор можно подставить mock/fake клиента при необходимости.
        this.userApiClient = userApiClient;
    }

    public UserResponse getUserById(int userId) {
        ValidatableResponse response = getUserRaw(userId);
        // extract().as(...) преобразует JSON тела в Java-модель, используя Jackson под капотом.
        return response.extract().as(UserResponse.class);
    }

    /**
     * Сценарий создания пользователя.
     * <p>
     * Здесь же проверяем, что ответ вернул статус 201 и преобразуем тело в модель.
     */
    public CreateUserResponse createUser(CreateUserRequest request) {
        ValidatableResponse response = userApiClient.createUser(request)
                // Код 201 означает "создано" — это ключевой контракт для появления новой сущности.
                .statusCode(201);
        return response.extract().as(CreateUserResponse.class);
    }

    /**
     * Отдаем "сырой" ответ, чтобы тесты могли дополнительно валидировать JSON Schema.
     */
    public ValidatableResponse getUserRaw(int userId) {
        return userApiClient.getUser(userId)
                // Статус 200 фиксирует ожидаемое поведение эндпоинта; при изменении контракта тест упадет.
                .statusCode(200);
    }
}

