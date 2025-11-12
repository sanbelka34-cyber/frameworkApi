package com.example.framework.clients;

import com.example.framework.models.request.CreateUserRequest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;

/**
 * Пример конкретного клиента.
 * <p>
 * Содержит методы, которые описывают прямое обращение к HTTP-эндпоинтам.
 * Тут нет бизнес-логики — только сборка запросов и проверка базовых статусов.
 */
public class UserApiClient extends BaseApiClient {

    // Базовая часть пути для всех пользовательских операций.
    private static final String USERS_ENDPOINT = "/api/users";

    /**
     * Получить пользователя по идентификатору.
     * <p>
     * Возвращаем {@link ValidatableResponse}, чтобы сервис/тест мог сам решить, как его валидировать.
     */
    public ValidatableResponse getUser(int userId) {
        return logAndValidate(
                withApiKey(given())
                        .basePath("%s/%d".formatted(USERS_ENDPOINT, userId))
                        .when()
                        // then() переводит ответ в режим проверок/валидаций.
                        .get()
                        .then());
    }

    /**
     * Создать пользователя.
     * <p>
     * Здесь выставляем Content-Type и сериализуем тело из POJO.
     */
    public ValidatableResponse createUser(CreateUserRequest request) {
        return logAndValidate(
                withApiKey(given())
                        .basePath(USERS_ENDPOINT)
                        // ContentType.JSON подсказывает Rest Assured, что тело тела нужно сериализовать в JSON.
                        .contentType(ContentType.JSON)
                        .body(request)
                        // POST будет выполнен с базовым URL, указанным в RequestSpecification.
                        .when()
                        .post()
                        .then());
    }
}

