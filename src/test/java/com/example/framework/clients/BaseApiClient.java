package com.example.framework.clients;

import com.example.framework.config.ConfigManager;
import com.example.framework.config.EnvironmentConfig;
import com.example.framework.http.RequestSpecificationFactory;
import com.example.framework.http.ResponseSpecificationFactory;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Базовый класс для HTTP-клиентов.
 * <p>
 * Здесь собраны вспомогательные методы, которые будут одинаковы для всех API:
 * настройка спецификаций, добавление авторизации, общие проверки.
 */
public abstract class BaseApiClient {

    /**
     * Базовая точка входа в Rest Assured.
     * Возвращает {@code RequestSpecification} со всеми нативными настройками (baseUrl, таймауты, фильтры).
     */
    protected RequestSpecification given() {
        return RestAssured.given().spec(RequestSpecificationFactory.baseSpec());
    }

    /**
     * Общая спецификация для валидного ответа.
     * Клиенты могут использовать её, чтобы прогонять стандартные проверки.
     */
    protected ResponseSpecification okResponse() {
        return ResponseSpecificationFactory.okResponseSpec();
    }

    /**
     * Если в конфиге указан API-ключ, добавляем его в каждый запрос.
     * В противном случае просто возвращаем спецификацию как есть.
     */
    protected RequestSpecification withApiKey(RequestSpecification requestSpecification) {
        EnvironmentConfig.AuthConfig auth = ConfigManager.getConfig().getAuth();
        if (auth != null && auth.getApiKey() != null && !auth.getApiKey().isBlank()) {
            requestSpecification.header("X-API-KEY", auth.getApiKey());
        }
        return requestSpecification;
    }

    /**
     * Выполняет стандартные проверки (например, таймаут) и возвращает {@link ValidatableResponse}.
     * Можно расширить, если понадобятся дополнительные глобальные ожидания.
     */
    protected ValidatableResponse logAndValidate(ValidatableResponse response) {
        return response.spec(okResponse());
    }
}

