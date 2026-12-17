package ru.spbsut.fileanalyzer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SizeFormatterTest {

    @Test
    void formatBytes() {
        assertEquals("500 Б", SizeFormatter.format(500));
    }

    @Test
    void formatKilobytes() {
        assertEquals("1.0 КБ", SizeFormatter.format(1024));
    }

    @Test
    void formatMegabytes() {
        assertEquals("1.0 МБ", SizeFormatter.format(1024L * 1024L));
    }
}