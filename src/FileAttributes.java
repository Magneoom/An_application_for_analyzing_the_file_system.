import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileOwnerAttributeView;
import java.nio.file.attribute.UserPrincipal;

public class FileAttributes {
    private final long size;
    private final String creationTime;
    private final String owner;

    private FileAttributes(long size, String creationTime, String owner) {
        this.size = size;
        this.creationTime = creationTime;
        this.owner = owner;
    }

    public static FileAttributes read(Path path) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            long size = attrs.isDirectory() ? 0 : attrs.size();
            String creationTime = attrs.creationTime().toString();

            FileOwnerAttributeView ownerView = Files.getFileAttributeView(path, FileOwnerAttributeView.class);
            String owner = "недоступно";
            if (ownerView != null) {
                UserPrincipal principal = ownerView.getOwner();
                if (principal != null) {
                    owner = principal.getName();
                }
            }
            return new FileAttributes(size, creationTime, owner);
        } catch (IOException | SecurityException e) {
            return new FileAttributes(0, "недоступно", "недоступно");
        }
    }

    public long getSize() { return size; }
    public String getCreationTime() { return creationTime; }
    public String getOwner() { return owner; }
}