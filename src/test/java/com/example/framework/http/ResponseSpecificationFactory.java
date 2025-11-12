package com.example.framework.http;

import com.example.framework.config.ConfigManager;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.hamcrest.Matchers;

/**
 * Общие ожидания к ответам (ResponseSpecification).
 * <p>
 * В Rest Assured это удобный способ задать "базовые" проверки:
 * например, все ответы должны приходить быстрее заданного таймаута.
 */
public final class ResponseSpecificationFactory {

    // Храним готовую спецификацию, чтобы не пересоздавать билдера при каждом запросе.
    private static volatile ResponseSpecification okResponseSpecification;

    private ResponseSpecificationFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Возвращает спецификацию для "хорошего" ответа (по умолчанию — просто проверка таймаута).
     * При необходимости можно расширить, например добавить проверку заголовков.
     */
    public static ResponseSpecification okResponseSpec() {
        if (okResponseSpecification == null) {
            synchronized (ResponseSpecificationFactory.class) {
                if (okResponseSpecification == null) {
                    long timeoutMs = ConfigManager.getConfig().getRequestTimeout();
                    okResponseSpecification = new ResponseSpecBuilder()
                            // Используем Hamcrest-матчер, чтобы сравнивать время ответа с таймаутом.
                            .expectResponseTime(Matchers.lessThan(timeoutMs))
                            .build();
                }
            }
        }
        return okResponseSpecification;
    }

    public static void reset() {
        okResponseSpecification = null;
    }
}

