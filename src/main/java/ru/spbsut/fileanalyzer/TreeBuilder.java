package ru.spbsut.fileanalyzer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Класс для построения дерева файловой системы и подсчёта суммарных размеров.
 */
public class TreeBuilder {

    private static final Logger LOGGER = LogManager.getLogger(TreeBuilder.class);

    /**
     * Строит дерево файловой системы для указанного корневого пути.
     *
     * @param root корневой каталог
     * @return корневой узел построенного дерева
     * @throws IllegalArgumentException если путь не существует или не является каталогом
     */
    public static FileNode build(Path root) {
        if (root == null || !Files.exists(root)) {
            throw new IllegalArgumentException("Путь не существует: " + root);
        }
        if (!Files.isDirectory(root)) {
            throw new IllegalArgumentException("Указанный путь не является каталогом: " + root);
        }

        LOGGER.info("Начало анализа каталога: {}", root);
        FileAttributes rootAttrs = FileAttributes.read(root);
        FileNode rootNode = new FileNode(root, true, rootAttrs);
        populateDirectory(rootNode, root);
        long total = calculateSizes(rootNode);
        rootNode.setTotalSize(total);
        LOGGER.info("Анализ завершён. Суммарный размер: {} байт", total);
        return rootNode;
    }

    /**
     * Рекурсивно заполняет узел каталога дочерними элементами.
     *
     * @param parentNode узел-родитель
     * @param dirPath путь каталога
     */
    private static void populateDirectory(FileNode parentNode, Path dirPath) {
        List<Path> entries;
        try (Stream<Path> stream = Files.list(dirPath)) {
            entries = stream
                    .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()))
                    .collect(Collectors.toList());
        } catch (AccessDeniedException e) {
            LOGGER.warn("Нет доступа к каталогу: {}", dirPath);
            return;
        } catch (IOException | SecurityException e) {
            LOGGER.error("Ошибка чтения каталога {}: {}", dirPath, e.getMessage());
            return;
        }

        for (Path entry : entries) {
            try {
                boolean isDir = Files.isDirectory(entry, LinkOption.NOFOLLOW_LINKS);
                FileAttributes attrs = FileAttributes.read(entry);
                FileNode child = new FileNode(entry, isDir, attrs);
                parentNode.getChildren().add(child);

                if (isDir && !Files.isSymbolicLink(entry)) {
                    populateDirectory(child, entry);
                }
            } catch (SecurityException e) {
                LOGGER.warn("Нарушение безопасности при доступе к: {}", entry);
            } catch (Exception e) {
                LOGGER.error("Ошибка обработки {}: {}", entry, e.getMessage());
            }
        }
    }

    /**
     * Рекурсивно вычисляет суммарный размер каталога.
     *
     * @param node узел дерева
     * @return суммарный размер в байтах
     */
    public static long calculateSizes(FileNode node) {
        if (!node.isDirectory()) {
            return node.getOwnSize();
        }
        long sum = node.childrenStream()
                .mapToLong(TreeBuilder::calculateSizes)
                .sum();
        node.setTotalSize(sum);
        return sum;
    }
}