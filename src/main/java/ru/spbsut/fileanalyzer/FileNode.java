package ru.spbsut.fileanalyzer;

import javafx.scene.control.TreeItem;

import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Модель узла дерева файловой системы для JavaFX TreeView.
 */
public class FileNode extends TreeItem<FileNode> {

    private final Path path;
    private final boolean directory;
    private final long ownSize;
    private final String creationTime;
    private final String owner;
    private long totalSize;

    /**
     * Создаёт узел дерева.
     *
     * @param path путь к файлу или каталогу
     * @param directory признак того, что узел является каталогом
     * @param attributes прочитанные атрибуты файла
     */
    public FileNode(Path path, boolean directory, FileAttributes attributes) {
        super(null);
        setValue(this);
        this.path = path;
        this.directory = directory;
        this.ownSize = attributes.getSize();
        this.creationTime = attributes.getCreationTime();
        this.owner = attributes.getOwner();
        this.totalSize = directory ? 0L : ownSize;
    }

    /**
     * Возвращает поток дочерних узлов.
     *
     * @return поток дочерних элементов FileNode
     */
    public Stream<FileNode> childrenStream() {
        return getChildren().stream().map(TreeItem::getValue);
    }

    /**
     * Возвращает путь к файлу или каталогу.
     *
     * @return путь
     */
    public Path getFilePath() {
        return path;
    }

    /**
     * Проверяет, является ли узел каталогом.
     *
     * @return true, если узел является каталогом
     */
    public boolean isDirectory() {
        return directory;
    }

    /**
     * Возвращает собственный размер файла.
     *
     * @return размер файла в байтах
     */
    public long getOwnSize() {
        return ownSize;
    }

    /**
     * Возвращает суммарный размер каталога с учётом вложенных элементов.
     *
     * @return суммарный размер в байтах
     */
    public long getTotalSize() {
        return totalSize;
    }

    /**
     * Устанавливает суммарный размер каталога.
     *
     * @param totalSize суммарный размер в байтах
     */
    public void setTotalSize(long totalSize) {
        this.totalSize = totalSize;
    }

    /**
     * Возвращает время создания файла.
     *
     * @return время создания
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

    /**
     * Возвращает отображаемое имя узла с размером.
     *
     * @return строка для отображения в TreeView
     */
    @Override
    public String toString() {
        String name = path.getFileName() == null ? path.toString() : path.getFileName().toString();
        long displaySize = directory ? totalSize : ownSize;
        if (displaySize > 0) {
            return name + " [" + SizeFormatter.format(displaySize) + "]";
        }
        return name;
    }
}