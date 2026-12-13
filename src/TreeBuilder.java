import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class TreeBuilder {

    public static FileNode build(Path root) {
        FileNode rootNode = new FileNode(root);
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (dir.equals(root)) return FileVisitResult.CONTINUE;
                    FileNode node = findParentNode(rootNode, dir);
                    if (node != null) {
                        node.add(new FileNode(dir));
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    FileNode parent = findParentNode(rootNode, file.getParent());
                    if (parent != null) {
                        FileNode fileNode = new FileNode(file);
                        fileNode.addSize(attrs.size());
                        parent.add(fileNode);
                        propagateSize(rootNode, file.getParent(), attrs.size());
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    if (exc instanceof AccessDeniedException) {
                        System.err.println("Нет доступа: " + file);
                        return FileVisitResult.CONTINUE;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            System.err.println("Ошибка обхода: " + e.getMessage());
        }
        return rootNode;
    }

    private static FileNode findParentNode(FileNode root, Path target) {
        if (target == null || target.equals(root.getFilePath())) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            FileNode child = (FileNode) root.getChildAt(i);
            if (child.getFilePath().equals(target)) return child;
            FileNode found = findParentNode(child, target);
            if (found != null) return found;
        }
        return null;
    }

    private static void propagateSize(FileNode root, Path dir, long size) {
        FileNode node = findParentNode(root, dir);
        while (node != null) {
            node.addSize(size);
            node = (FileNode) node.getParent();
        }
    }
}