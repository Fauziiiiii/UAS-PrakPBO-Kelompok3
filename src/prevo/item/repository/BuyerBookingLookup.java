package prevo.item.repository;

import java.util.Optional;

/**
 * Kontrak sambungan ke modul Transaksi tanpa mengikat modul Barang
 * langsung pada class milik modul Transaksi (DIP).
 */
public interface BuyerBookingLookup {
    Optional<BookingSummary> findPendingBooking(int itemId, int buyerId);

    final class BookingSummary {
        private final int transactionId;
        private final String status;
        private final double agreedPrice;

        public BookingSummary(int transactionId, String status, double agreedPrice) {
            this.transactionId = transactionId;
            this.status = status;
            this.agreedPrice = agreedPrice;
        }

        public int getTransactionId() { return transactionId; }
        public String getStatus() { return status; }
        public double getAgreedPrice() { return agreedPrice; }
    }
}
