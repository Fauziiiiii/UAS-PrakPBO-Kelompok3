package prevo.item.storage;

/**
 * Kontrak penyimpanan foto barang (DIP).
 */
public interface ItemPhotoStorage {
    PhotoStoreResult store(String sourcePath);

    final class PhotoStoreResult {
        private final boolean success;
        private final String storedPath;
        private final String error;

        private PhotoStoreResult(boolean success, String storedPath, String error) {
            this.success = success;
            this.storedPath = storedPath;
            this.error = error;
        }

        public static PhotoStoreResult ok(String storedPath) {
            return new PhotoStoreResult(true, storedPath, null);
        }

        public static PhotoStoreResult fail(String error) {
            return new PhotoStoreResult(false, null, error);
        }

        public boolean isSuccess() { return success; }
        public String getStoredPath() { return storedPath; }
        public String getError() { return error; }
    }
}
