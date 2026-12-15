package prevo.transaction;

import prevo.core.PrevoException;
import prevo.core.enums.TransactionStatus;

public abstract class TransactionState {

    public abstract String getStatusLabel();

    public abstract boolean canUpdateDeal();

    public abstract boolean canSellerConfirm();

    public abstract boolean canBuyerComplete();

    public abstract boolean canCancel();

    public abstract boolean canReview();

    public abstract boolean isExpirable();

    // Memetakan kombinasi status DB dan flag konfirmasi/expiry ke state transaksi.
    public static TransactionState from(
            TransactionStatus status,
            boolean sellerConfirmed,
            boolean expiryDisabled) {
        if (status == null) {
            throw new PrevoException("Status transaksi tidak boleh kosong.");
        }
        return switch (status) {
            case SELESAI -> new CompletedState();
            case DIBATALKAN -> new CancelledState();
            case PENDING -> {
                if (sellerConfirmed) {
                    yield new HandoverConfirmedState();
                }
                if (expiryDisabled) {
                    yield new DealAgreedState();
                }
                yield new PendingBookingState();
            }
        };
    }
}
