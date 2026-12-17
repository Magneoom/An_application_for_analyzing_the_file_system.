package ru.spbsut.fileanalyzer;

import java.util.Locale;

/**
 * Утилитарный класс для форматирования размера в байтах в человекочитаемый вид.
 */
public final class SizeFormatter {

    /**
     * Приватный конструктор, запрещающий создание экземпляров утилитарного класса.
     */
    private SizeFormatter() {
    }

    /**
     * Форматирует размер в байтах в строку с единицами измерения.
     *
     * @param bytes размер в байтах
     * @return отформатированная строка с единицами измерения (Б, КБ, МБ, ГБ)
     */
    public static String format(long bytes) {
        if (bytes < 1024) {
            return bytes + " Б";
        }
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f КБ", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.1f МБ", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.1f ГБ", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}