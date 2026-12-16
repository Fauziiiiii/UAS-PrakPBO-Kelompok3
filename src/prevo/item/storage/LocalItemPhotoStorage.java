package prevo.item.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Implementasi lokal penyimpanan foto barang ke folder uploads/items/.
 */
public class LocalItemPhotoStorage implements ItemPhotoStorage {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_BYTES = 5L * 1024L * 1024L;

    private final Path targetDir;

    public LocalItemPhotoStorage(Path targetDir) {
        this.targetDir = targetDir;
    }

    @Override
    public PhotoStoreResult store(String sourcePath) {
        if (sourcePath == null || sourcePath.isBlank()) {
            return PhotoStoreResult.ok(null);
        }

        Path src = Path.of(sourcePath.trim());
        if (!Files.exists(src) || !Files.isRegularFile(src)) {
            return PhotoStoreResult.fail("File foto tidak ditemukan: " + sourcePath);
        }

        String fileName = src.getFileName().toString();
        int dot = fileName.lastIndexOf('.');
        String ext = (dot >= 0) ? fileName.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            return PhotoStoreResult.fail("Format foto harus JPG, JPEG, PNG, atau WEBP.");
        }

        try {
            if (Files.size(src) > MAX_BYTES) {
                return PhotoStoreResult.fail("Ukuran foto maksimal 5 MB.");
            }
            Files.createDirectories(targetDir);
            String newName = "item_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
            Path dest = targetDir.resolve(newName);
            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
            return PhotoStoreResult.ok("uploads/items/" + newName);
        } catch (IOException e) {
            return PhotoStoreResult.fail("Gagal menyimpan foto: " + e.getMessage());
        }
    }
}
