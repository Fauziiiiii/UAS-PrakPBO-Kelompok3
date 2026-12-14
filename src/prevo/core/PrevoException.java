package prevo.core;

/** Exception aturan bisnis PREVO (unchecked, seperti TransactionException pada contoh resmi). */
public class PrevoException extends RuntimeException {

    public PrevoException(String message) {
        super(message);
    }

    public PrevoException(String message, Throwable cause) {
        super(message, cause);
    }
}
