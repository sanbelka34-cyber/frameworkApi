package com.example.framework.validators;

import com.example.framework.models.response.CreateUserResponse;
import com.example.framework.models.response.UserResponse;
import org.assertj.core.api.Assertions;

/**
 * Класс с удобными методами-проверками.
 * <p>
 * Вместо того чтобы в каждом тесте писать одни и те же ассерты, выносим их сюда.
 * Это упрощает поддержку: если бизнес-правило изменилось — правим одно место.
 */
public final class UserResponseValidator {

    private UserResponseValidator() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Проверяем, что данные пользователя пришли корректно.
     */
    public static void assertExistingUser(UserResponse userResponse, int expectedId) {
        Assertions.assertThat(userResponse)
                // AssertJ позволяет писать цепочки проверок с понятными сообщениями об ошибках.
                .as("User response should not be null")
                .isNotNull();

        Assertions.assertThat(userResponse.getData())
                .as("User data should be present")
                .isNotNull()
                .satisfies(data -> {
                    // Внутри satisfies можно писать несколько утверждений сразу, не потеряв ссылку на объект.
                    Assertions.assertThat(data.getId()).isEqualTo(expectedId);
                    Assertions.assertThat(data.getEmail()).isNotBlank();
                    Assertions.assertThat(data.getFirstName()).isNotBlank();
                    Assertions.assertThat(data.getLastName()).isNotBlank();
                });
    }

    /**
     * Проверяем, что пользователь создан и сервер вернул важные поля.
     */
    public static void assertUserCreated(CreateUserResponse response, String expectedName, String expectedJob) {
        Assertions.assertThat(response)
                .as("Create user response should not be null")
                .isNotNull();

        Assertions.assertThat(response.getName()).isEqualTo(expectedName);
        Assertions.assertThat(response.getJob()).isEqualTo(expectedJob);
        Assertions.assertThat(response.getId()).isNotBlank();
        Assertions.assertThat(response.getCreatedAt()).isNotNull();
    }
}

