package com.example.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Утилитный класс для чтения настроек окружения.
 * <p>
 * Основной сценарий: тесты вызывают {@link #getConfig()}, получают объект {@link EnvironmentConfig}
 * и далее передают значения в Rest Assured.
 * <p>
 * Джуну важно помнить: мы читаем YAML один раз и кешируем результат, чтобы не перегружать файловую систему.
 */
public final class ConfigManager {

    // Значение по умолчанию: используем dev, если явное окружение не задано.
    private static final String DEFAULT_ENV = "dev";
    // Папка внутри resources, где лежат YAML-файлы с конфигами.
    private static final String CONFIG_FOLDER = "config";
    // ObjectMapper с YAMLFactory умеет читать YAML так же легко, как JSON.
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    // Кеш последнего загруженного конфига, чтобы не перечитывать файл каждый раз.
    private static EnvironmentConfig cachedConfig;

    private ConfigManager() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Отдает текущую конфигурацию.
     * Кешируем её, чтобы не парсить YAML на каждый запрос.
     */
    public static EnvironmentConfig getConfig() {
        if (Objects.isNull(cachedConfig)) {
            cachedConfig = loadConfig(resolveEnv());
        }
        return cachedConfig;
    }

    /**
     * Полностью сбрасывает кеш и перечитывает настройки.
     * В тестах вызываем, когда меняем глобальные переменные (например, baseUrl).
     */
    public static void reload() {
        cachedConfig = null;
        getConfig();
    }

    /**
     * Определяем, какое окружение использовать.
     * Приоритет: системное свойство "env" -> переменная окружения "ENV" -> дефолт "dev".
     * Такой порядок удобен для CI/CD: можно быстро переключить профиль без правки кода.
     */
    private static String resolveEnv() {
        String env = System.getProperty("env");
        if (env == null || env.isBlank()) {
            env = System.getenv("ENV");
        }
        return (env == null || env.isBlank()) ? DEFAULT_ENV : env.toLowerCase();
    }

    /**
     * Читает YAML-файл с настройками и превращает его в объект {@link EnvironmentConfig}.
     * Файлы лежат в classpath по пути config/{env}.yaml.
     */
    private static EnvironmentConfig loadConfig(String env) {
        String fileName = "%s/%s.yaml".formatted(CONFIG_FOLDER, env);
        // Через ClassLoader можно получить доступ к файлам из resources независимо от конкретного диска/IDE.
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new IllegalStateException("Configuration file not found on classpath: " + fileName);
            }
            EnvironmentConfig config = YAML_MAPPER.readValue(inputStream, EnvironmentConfig.class);
            applyRuntimeOverrides(config);
            validate(config, env);
            return config;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load config for env '%s' from classpath resource %s".formatted(env, fileName), ex);
        }
    }

    /**
     * Простая валидация, чтобы сразу узнать об обязательных полях.
     * Если чего-то не хватает, падаем с понятным сообщением.
     */
    private static void validate(EnvironmentConfig config, String env) {
        if (config == null) {
            throw new IllegalStateException("Configuration file for env '%s' is empty".formatted(env));
        }
        if (config.getBaseUrl() == null || config.getBaseUrl().isBlank()) {
            throw new IllegalStateException("Missing 'baseUrl' in configuration for env '%s'".formatted(env));
        }
        if (config.getRequestTimeout() <= 0) {
            throw new IllegalStateException("Missing or invalid 'requestTimeout' in configuration for env '%s'".formatted(env));
        }
    }

    /**
     * Сюда можно добавлять динамическое переопределение значений.
     * Сейчас меняем baseUrl через системное свойство, что удобно для локального WireMock.
     */
    private static void applyRuntimeOverrides(EnvironmentConfig config) {
        String runtimeBaseUrl = System.getProperty("baseUrl");
        if (runtimeBaseUrl != null && !runtimeBaseUrl.isBlank()) {
            config.setBaseUrl(runtimeBaseUrl);
        }
    }
}

