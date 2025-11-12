package com.example.framework.utils;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Утилита для повторных попыток.
 * <p>
 * Иногда API может отвечать нестабильно (например, при eventual consistency).
 * Вместо дублирования логики ретрая, выносим её в один метод.
 */
public final class RetryUtils {

    private RetryUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Выполняет действие несколько раз с задержкой.
     *
     * @param action   лямбда, которую нужно выполнить (например, вызов API)
     * @param attempts максимальное количество попыток
     * @param delay    пауза между попытками
     */
    public static <T> T executeWithRetry(Supplier<T> action, int attempts, Duration delay) {
        // Храним последнюю ошибку, чтобы после завершения цикла отдать её наружу.
        RuntimeException lastException = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                return action.get();
            } catch (RuntimeException ex) {
                lastException = ex;
                if (attempt == attempts) {
                    break;
                }
                sleep(delay);
            }
        }
        throw new IllegalStateException("Action failed after %d attempts".formatted(attempts), lastException);
    }

    /**
     * Оборачиваем {@link Thread#sleep(long)} и корректно обрабатываем InterruptedException.
     */
    private static void sleep(Duration delay) {
        try {
            Thread.sleep(delay.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Retry sleep interrupted", e);
        }
    }
}

