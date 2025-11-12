package com.example.framework.http;

import com.example.framework.config.ConfigManager;
import com.example.framework.config.EnvironmentConfig;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.specification.RequestSpecification;
import io.restassured.builder.RequestSpecBuilder;

import java.util.List;

/**
 * Фабрика базовой {@link RequestSpecification} для Rest Assured.
 * <p>
 * Вынесли в отдельный класс, чтобы не копировать одинаковые настройки в каждом клиенте.
 * Пример использования: {@code given().spec(RequestSpecificationFactory.baseSpec())}.
 */
public final class RequestSpecificationFactory {

    // volatile гарантирует, что все потоки увидят актуальную ссылку на спецификацию после инициализации.
    private static volatile RequestSpecification baseSpecification;

    private RequestSpecificationFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Возвращает общую спецификацию запросов.
     * Реализована как lazy-singleton: создается один раз, затем переиспользуется во всех тестах.
     */
    public static RequestSpecification baseSpec() {
        if (baseSpecification == null) {
            synchronized (RequestSpecificationFactory.class) {
                if (baseSpecification == null) {
                    baseSpecification = buildBaseSpec();
                }
            }
        }
        return baseSpecification;
    }

    /**
     * Сбрасывает кешированную спецификацию.
     * Используем в тестах, когда динамически меняем конфигурацию (например, подменяем baseUrl на WireMock).
     */
    public static void reset() {
        baseSpecification = null;
    }

    /**
     * Здесь собираем все параметры, общие для запросов:
     * baseUrl, таймауты, фильтры, заголовки и т.д.
     */
    private static RequestSpecification buildBaseSpec() {
        EnvironmentConfig config = ConfigManager.getConfig();
        int timeout = config.getRequestTimeout();

        RestAssuredConfig restAssuredConfig = RestAssuredConfig.config()
                // LogConfig управляет тем, как Rest Assured пишет логи; включаем автологирование при падении.
                .logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails())
                // HttpClientConfig позволяет прокинуть таймауты в низкоуровневый Apache HttpClient.
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout));

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setConfig(restAssuredConfig)
                // relaxedHTTPSValidation позволяет работать с self-signed сертификатами на стендах.
                .setRelaxedHTTPSValidation()
                // Accept указываем универсальный, чтобы сервер не ругался на неожиданный формат.
                .setAccept("*/*")
                // Content-Type по умолчанию — JSON, самая частая схема для REST API.
                .setContentType("application/json");

        // Подключаем фильтры (логирование, Allure).
        // Это делается через отдельную фабрику, чтобы легко переопределять набор фильтров.
        List<Filter> filters = FilterProvider.defaultFilters();
        if (!filters.isEmpty()) {
            builder.addFilters(filters);
        }

        return builder.build();
    }
}

