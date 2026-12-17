package ru.spbsut.fileanalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TreeBuilderTest {

    @Test
    void buildTreeAndCalculateSizes(@TempDir Path tempDir) throws IOException {
        Path subDir = Files.createDirectory(tempDir.resolve("sub"));
        Files.writeString(tempDir.resolve("a.txt"), "12345");
        Files.writeString(subDir.resolve("b.txt"), "1234567890");

        FileNode root = TreeBuilder.build(tempDir);

        assertEquals(2, root.getChildren().size());
        long expected = Files.size(tempDir.resolve("a.txt")) + Files.size(subDir.resolve("b.txt"));
        assertEquals(expected, root.getTotalSize());

        FileNode subNode = root.childrenStream()
                .filter(FileNode::isDirectory)
                .findFirst()
                .orElseThrow();
        assertEquals(Files.size(subDir.resolve("b.txt")), subNode.getTotalSize());
    }

    @Test
    void buildThrowsOnNonExistentPath() {
        Path fake = Path.of("non_existent_path_12345");
        assertThrows(IllegalArgumentException.class, () -> TreeBuilder.build(fake));
    }
}