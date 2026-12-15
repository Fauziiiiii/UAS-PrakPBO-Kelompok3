package prevo.transaction;

import java.time.Instant;
import java.util.List;
import prevo.auth.User;
import prevo.core.PrevoException;

public class TransactionService {

    private final TransactionRepository transactions;
    private final BookableItemRepository items;

    public TransactionService(TransactionRepository transactions, BookableItemRepository items) {
        this.transactions = transactions;
        this.items = items;
    }

    public int createBooking(int itemId, User buyer) {
        if (buyer == null || !buyer.canTransact()) {
            throw new PrevoException("Akun ini tidak diperbolehkan melakukan booking.");
        }
        BookableItem item = items.findById(itemId)
                .orElseThrow(() -> new PrevoException("Barang ID " + itemId + " tidak ditemukan."));
        if (!item.canBeBooked()) {
            throw new PrevoException("Barang tidak tersedia untuk dibooking (status: " + item.getStatus() + ").");
        }
        if (item.getSeller().getId() == buyer.getId()) {
            throw new PrevoException("Penjual tidak dapat membooking barang miliknya sendiri.");
        }
        return transactions.createBooking(itemId, buyer.getId());
    }

    public void updateDeal(int txId, User seller, long agreedPrice, String location, Instant meetupTime) {
        Transaction tx = requireTransaction(txId);
        if (seller == null || tx.getSeller().getId() != seller.getId()) {
            throw new PrevoException("Hanya penjual yang dapat memperbarui detail kesepakatan.");
        }
        if (!tx.getState().canUpdateDeal()) {
            throw new PrevoException(
                    "Kesepakatan tidak dapat diubah pada state: " + tx.getState().getStatusLabel());
        }
        if (agreedPrice < 0) {
            throw new PrevoException("Harga kesepakatan tidak boleh negatif.");
        }
        transactions.saveDeal(txId, seller.getId(), agreedPrice, location, meetupTime);
    }

    public void lockDeal(int txId, User seller) {
        Transaction tx = requireTransaction(txId);
        if (seller == null || tx.getSeller().getId() != seller.getId()) {
            throw new PrevoException("Hanya penjual yang dapat mengunci kesepakatan transaksi.");
        }
        if (!tx.getState().canUpdateDeal()) {
            throw new PrevoException(
                    "Transaksi tidak dapat dikunci pada state: " + tx.getState().getStatusLabel());
        }
        transactions.disableExpiry(txId, seller.getId());
    }

    public void confirm(int txId, User actor, CodConfirmationHandler handler) {
        if (handler == null) {
            throw new PrevoException("Handler konfirmasi wajib disediakan.");
        }
        Transaction tx = requireTransaction(txId);
        handler.confirm(tx, actor, transactions);
    }

    public void cancel(int txId, User actor, String reason) {
        Transaction tx = requireTransaction(txId);
        if (actor == null
                || (tx.getBuyer().getId() != actor.getId() && tx.getSeller().getId() != actor.getId())) {
            throw new PrevoException("Anda tidak memiliki hak membatalkan transaksi ini.");
        }
        if (!tx.getState().canCancel()) {
            throw new PrevoException(
                    "Transaksi tidak dapat dibatalkan pada state: " + tx.getState().getStatusLabel());
        }
        transactions.cancel(txId, actor.getId(), reason);
    }

    public Transaction getById(int txId) {
        return requireTransaction(txId);
    }

    public List<Transaction> listByBuyer(User buyer) {
        if (buyer == null) {
            throw new PrevoException("Pengguna belum login.");
        }
        return transactions.findByBuyer(buyer.getId());
    }

    public List<Transaction> listBySeller(User seller) {
        if (seller == null) {
            throw new PrevoException("Pengguna belum login.");
        }
        return transactions.findBySeller(seller.getId());
    }

    private Transaction requireTransaction(int txId) {
        return transactions.findById(txId)
                .orElseThrow(() -> new PrevoException("Transaksi ID " + txId + " tidak ditemukan."));
    }
}
