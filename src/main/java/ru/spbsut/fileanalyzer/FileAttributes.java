package ru.spbsut.fileanalyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileOwnerAttributeView;
import java.nio.file.attribute.UserPrincipal;

/**
 * Класс для чтения метаданных файла или каталога.
 */
public class FileAttributes {

    private static final Logger LOGGER = LogManager.getLogger(FileAttributes.class);

    private final long size;
    private final String creationTime;
    private final String owner;

    /**
     * Создаёт объект с атрибутами файла.
     *
     * @param size размер в байтах
     * @param creationTime время создания
     * @param owner имя владельца
     */
    public FileAttributes(long size, String creationTime, String owner) {
        this.size = size;
        this.creationTime = creationTime;
        this.owner = owner;
    }

    /**
     * Читает атрибуты указанного пути с безопасной обработкой исключений.
     *
     * @param path путь к файлу или каталогу
     * @return объект с прочитанными атрибутами
     */
    public static FileAttributes read(Path path) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            long size = attrs.isDirectory() ? 0L : attrs.size();
            String creationTime = attrs.creationTime().toString();
            String owner = readOwner(path);
            return new FileAttributes(size, creationTime, owner);
        } catch (Exception e) {
            LOGGER.warn("Не удалось прочитать атрибуты для {}: {}", path, e.getMessage());
            return new FileAttributes(0L, "Недоступно", "Недоступно");
        }
    }

    /**
     * Читает имя владельца файла или каталога.
     *
     * @param path путь к файлу или каталогу
     * @return имя владельца или строка "Недоступно"
     */
    private static String readOwner(Path path) {
        try {
            FileOwnerAttributeView ownerView = Files.getFileAttributeView(path, FileOwnerAttributeView.class);
            if (ownerView == null) {
                return "Недоступно";
            }
            UserPrincipal principal = ownerView.getOwner();
            return principal != null ? principal.getName() : "Недоступно";
        } catch (Exception e) {
            return "Недоступно";
        }
    }

    /**
     * Возвращает размер файла в байтах.
     *
     * @return размер в байтах
     */
    public long getSize() {
        return size;
    }

    /**
     * Возвращает время создания файла.
     *
     * @return строковое представление времени создания
     */
    public String getCreationTime() {
        return creationTime;
    }

    /**
     * Возвращает имя владельца файла.
     *
     * @return имя владельца
     */
    public String getOwner() {
        return owner;
    }
}