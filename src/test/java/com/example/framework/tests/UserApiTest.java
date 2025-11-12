package com.example.framework.tests;

import com.example.framework.config.ConfigManager;
import com.example.framework.data.UserDataFactory;
import com.example.framework.http.RequestSpecificationFactory;
import com.example.framework.http.ResponseSpecificationFactory;
import com.example.framework.models.request.CreateUserRequest;
import com.example.framework.models.response.CreateUserResponse;
import com.example.framework.models.response.UserResponse;
import com.example.framework.services.UserService;
import com.example.framework.utils.JsonUtils;
import com.example.framework.utils.ResourceUtils;
import com.example.framework.validators.UserResponseValidator;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.module.jsv.JsonSchemaValidator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

/**
 * Демонстрационный набор тестов, показывающий полный flow поверх фреймворка.
 * <p>
 * Ключевые моменты для джуна:
 * <ul>
 *     <li>WireMock поднимается как JUnit-расширение и эмулирует внешний API.</li>
 *     <li>Настройки Rest Assured подхватывают подмененный baseUrl, поэтому запросы идут в mock.</li>
 *     <li>Тесты читаются как сценарии высокого уровня благодаря сервисам и валидаторам.</li>
 * </ul>
 */
// Аннотация Allure: группирует результаты тестов по глобальному разделу "Public API".
@Epic("Public API")
// Дополнительная группировка в Allure, чтобы все тесты по пользователям лежали вместе.
@Feature("Users")
class UserApiTest {

    // JUnit 5 extension: автоматически стартует WireMock до тестов и останавливает после.
    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig()
                    // dynamicPort() позволяет избежать конфликтов портов, особенно в CI.
                    .dynamicPort()
                    // ResponseTemplateTransformer даёт возможность подставлять значения из запроса в ответ.
                    .extensions(new ResponseTemplateTransformer(false)))
            .configureStaticDsl(true)
            .build();

    private final UserService userService = new UserService();

    // @BeforeAll означает, что метод выполнится один раз после старта Extension и до всех тестов.
    @BeforeAll
    static void beforeAll() {
        // Задаем окружение и подменяем baseUrl на адрес WireMock.
        // Благодаря ConfigManager + RequestSpecificationFactory тесты дальше будут работать как будто
        // общаются с реальным API, хотя фактически мы обращаемся к локальному mock-серверу.
        System.setProperty("env", "dev");
        System.setProperty("baseUrl", wireMock.baseUrl());
        ConfigManager.reload();
        RequestSpecificationFactory.reset();
        ResponseSpecificationFactory.reset();
    }

    // @BeforeEach запускается перед каждым тестом; обеспечивает чистый state.
    @BeforeEach
    void setUp() {
        // Каждый тест начинается с чистого состояния WireMock.
        // Это важно, чтобы стабы из одного теста не влияли на другой.
        wireMock.resetAll();
    }

    // @AfterAll освобождает ресурсы, чтобы переменные не протекали в другие тестовые классы.
    @AfterAll
    static void tearDown() {
        System.clearProperty("baseUrl");
        ConfigManager.reload();
        RequestSpecificationFactory.reset();
        ResponseSpecificationFactory.reset();
    }

    // @Test сообщает JUnit, что метод нужно выполнить как тестовый сценарий.
    @Test
    // @Tag помогает запускать только smoke-набор, например через mvn -Dgroups=smoke.
    @Tag("smoke")
    // @Story — уровень Allure, отображает, какую пользовательскую историю покрывает тест.
    @Story("Получение данных пользователя")
    // Severity показывает важность сценария в отчете — критичный баг в таком тесте требует немедленной реакции.
    @Severity(SeverityLevel.CRITICAL)
    // DisplayName выводится в отчете/IDE вместо имени метода; делаем сообщение человекочитаемым.
    @DisplayName("Должны получить данные существующего пользователя")
    void shouldFetchExistingUser() {
        int userId = 2;

        // Подготавливаем mock-ответ. В реальном проекте здесь могли бы быть более сложные сценарии.
        wireMock.stubFor(get(urlEqualTo("/api/users/" + userId))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(ResourceUtils.readResourceAsString("data/user/get-user-2.json"))));

        var rawResponse = userService.getUserRaw(userId);
        // JsonSchemaValidator сверяет JSON с контрактом, лежащим в resources/schemas.
        rawResponse.body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user/get-user-schema.json"));

        UserResponse response = rawResponse.extract().as(UserResponse.class);
        UserResponseValidator.assertExistingUser(response, userId);
    }

    // Второй сценарий входиt в регрессию, поэтому отмечаем его отдельным тегом.
    @Test
    @Tag("regression")
    // История и описание другие: проверяем путь создания.
    @Story("Создание пользователя")
    // Нормальная важность означает: ошибка серьезная, но не блокирует критичный функционал.
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Должны успешно создать нового пользователя")
    void shouldCreateUser() {
        // Используем фабрику, чтобы тесты не зависели от конкретных значений.
        CreateUserRequest request = UserDataFactory.defaultUser();

        // Используем Response Template Transformer, чтобы вернуть в ответе те же значения,
        // которые пришли в запросе. Так мы имитируем работу настоящего сервера.
        wireMock.stubFor(post(urlEqualTo("/api/users"))
                .withRequestBody(equalToJson(JsonUtils.toJson(request), true, true))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withTransformers("response-template")
                        .withBody("""
                                {
                                  "name": "{{jsonPath request.body '$.name'}}",
                                  "job": "{{jsonPath request.body '$.job'}}",
                                  "id": "generated-id",
                                  "createdAt": "2024-01-01T00:00:00.000Z"
                                }
                                """)));

        CreateUserResponse response = userService.createUser(request);

        UserResponseValidator.assertUserCreated(response, request.getName(), request.getJob());
    }
}
