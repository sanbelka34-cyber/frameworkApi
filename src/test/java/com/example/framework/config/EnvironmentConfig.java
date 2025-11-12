package com.example.framework.config;

import lombok.Data;

/**
 * Container for environment-specific settings.
 * <p>
 * Каждое поле мапится на ключ из YAML-конфига в папке {@code src/test/resources/config}.
 * Джуну совет: если добавляете новый параметр в конфиг, нужно:
 * <ul>
 *     <li>Добавить поле здесь</li>
 *     <li>Указать значение в файлах {@code *.yaml}</li>
 * </ul>
 */
// Lombok-аннотация генерирует геттеры/сеттеры/equals/hashCode/toString, чтобы не писать их вручную.
@Data
public class EnvironmentConfig {
    /**
     * Базовый URL API, например https://api.dev.company.com.
     * Все клиенты будут начинать запросы с этого адреса.
     */
    private String baseUrl;

    /**
     * Таймаут запросов в миллисекундах.
     * Используем его, чтобы не зависать бесконечно, если сервер не отвечает.
     */
    private int requestTimeout;

    /**
     * Информация для авторизации (ключи, логин/пароль и т.д.).
     * Если API не требует аутентификации, можно оставить поля пустыми.
     */
    private AuthConfig auth;

    /**
     * Настройки логирования (включать/выключать).
     * Удобно, когда нужно быстро посмотреть тело запроса/ответа.
     */
    private LoggingConfig logging;

    /**
     * Вложенная структура с параметрами, отвечающими за авторизацию.
     * Наличие отдельных классов помогает сгруппировать связанные настройки.
     */
    @Data
    public static class AuthConfig {
        /**
         * API-ключ, который часто требуется передавать в заголовке (например, X-API-KEY).
         */
        private String apiKey;
        /**
         * Логин и пароль пригодятся, если API поддерживает Basic Auth или выдачу токена.
         */
        private String username;
        private String password;
    }

    /**
     * Раздел операторов включения логирования.
     * Можно расширять дополнительными флагами без изменения основного класса.
     */
    @Data
    public static class LoggingConfig {
        /**
         * Главный флаг: включаем/выключаем логирование запросов.
         */
        private boolean enabled;
        /**
         * Если true — логируем полные тела запросов и ответов.
         * Если false — оставляем только короткую информацию (метод/статус).
         */
        private boolean logRequestAndResponse;
    }
}

