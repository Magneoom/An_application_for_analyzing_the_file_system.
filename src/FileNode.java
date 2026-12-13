import javax.swing.tree.DefaultMutableTreeNode;
import java.nio.file.Path;

public class FileNode extends DefaultMutableTreeNode {
    private final Path path;
    private long totalSize;

    public FileNode(Path path) {
        super(path.getFileName() == null ? path.toString() : path.getFileName().toString());
        this.path = path;
        this.totalSize = 0;
    }

    public Path getFilePath() { return path; }

    public long getTotalSize() { return totalSize; }

    public void addSize(long delta) { this.totalSize += delta; }

    @Override
    public String toString() {
        if (totalSize > 0) {
            return getUserObject() + "  [" + formatSize(totalSize) + "]";
        }
        return String.valueOf(getUserObject());
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return String.format("%.1f КБ", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f МБ", bytes / (1024.0 * 1024));
        return String.format("%.1f ГБ", bytes / (1024.0 * 1024 * 1024));
    }
}