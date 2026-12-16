package prevo.item.service;

/**
 * Hasil operasi service yang terstruktur (menggantikan associative array di PHP).
 */
public final class ServiceResult {
    private final boolean success;
    private final String error;
    private final Integer itemId;
    private final String newStatus;

    private ServiceResult(boolean success, String error, Integer itemId, String newStatus) {
        this.success = success;
        this.error = error;
        this.itemId = itemId;
        this.newStatus = newStatus;
    }

    public static ServiceResult ok() {
        return new ServiceResult(true, null, null, null);
    }

    public static ServiceResult created(int itemId) {
        return new ServiceResult(true, null, itemId, null);
    }

    public static ServiceResult updated(String newStatus) {
        return new ServiceResult(true, null, null, newStatus);
    }

    public static ServiceResult fail(String error) {
        return new ServiceResult(false, error, null, null);
    }

    public boolean isSuccess() { return success; }
    public String getError() { return error; }
    public Integer getItemId() { return itemId; }
    public String getNewStatus() { return newStatus; }
}
