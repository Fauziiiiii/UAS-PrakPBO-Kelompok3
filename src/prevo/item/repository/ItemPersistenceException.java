package prevo.item.repository;

/**
 * Exception khusus kegagalan penyimpanan data modul Barang.
 */
public class ItemPersistenceException extends RuntimeException {
    public ItemPersistenceException(String message) {
        super(message);
    }

    public ItemPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
