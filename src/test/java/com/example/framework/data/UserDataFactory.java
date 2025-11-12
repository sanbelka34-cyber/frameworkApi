package com.example.framework.data;

import com.example.framework.models.request.CreateUserRequest;
import com.github.javafaker.Faker;

/**
 * Фабрика тестовых данных.
 * <p>
 * Вынесена отдельно, чтобы централизованно управлять генерацией случайных значений
 * и переиспользовать данные между тестами.
 */
public final class UserDataFactory {

    // Faker — библиотека для генерации правдоподобных данных (имена, должности, адреса и т.д.).
    private static final Faker FAKER = Faker.instance();

    private UserDataFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Создает "типового" пользователя для теста на создание.
     * Faker помогает сделать данные более реалистичными, но при необходимости
     * можно добавить перегрузку с ручными значениями.
     */
    public static CreateUserRequest defaultUser() {
        return CreateUserRequest.builder()
                .name(FAKER.name().fullName())
                .job(FAKER.job().title())
                .build();
    }
}

