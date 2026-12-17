package ru.spbsut.fileanalyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Точка входа в приложение.
 */
public class Main {

    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    /**
     * Запускает приложение и устанавливает глобальный обработчик необработанных исключений.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) ->
                LOGGER.error("Необработанное исключение в потоке {}: {}", t.getName(), e.getMessage(), e));

        LOGGER.info("Запуск приложения...");
        FileAnalyzerApp.launchApp(args);
    }
}