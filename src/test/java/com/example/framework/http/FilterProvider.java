package com.example.framework.http;

import com.example.framework.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.Filter;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Собирает фильтры Rest Assured (логирование, интеграция с Allure).
 * <p>
 * Фильтр — это перехватчик, который позволяет модифицировать запрос/ответ или логировать их.
 * Отдельный класс упрощает поддержку: например, можно быстро добавить retry-фильтр.
 */
public final class FilterProvider {

    private FilterProvider() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Стандартный набор фильтров для всех запросов.
     * Сейчас подключаем Allure и, при необходимости, логирование.
     */
    public static List<Filter> defaultFilters() {
        var filters = new ArrayList<Filter>();
        var loggingConfig = ConfigManager.getConfig().getLogging();

        // AllureRestAssured отвечает за прикрепление запросов/ответов в отчет Allure.
        filters.add(new AllureRestAssured());

        if (loggingConfig != null && loggingConfig.isEnabled()) {
            // Для локальной отладки удобно видеть полный запрос/ответ прямо в консоли.
            // На CI можно отключить через конфиг, чтобы не засорять логи чувствительными данными.
            PrintStream out = System.out;
            if (loggingConfig.isLogRequestAndResponse()) {
                filters.add(new RequestLoggingFilter(LogDetail.ALL, true, out));
                filters.add(new ResponseLoggingFilter(LogDetail.ALL, true, out));
            } else {
                filters.add(new RequestLoggingFilter(LogDetail.METHOD, out));
                filters.add(new ResponseLoggingFilter(LogDetail.STATUS, out));
            }
        }

        return filters;
    }
}

