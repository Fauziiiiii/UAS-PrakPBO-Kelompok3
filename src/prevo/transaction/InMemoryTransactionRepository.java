package prevo.transaction;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.core.PrevoException;
import prevo.core.enums.ItemStatus;
import prevo.core.enums.TransactionStatus;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final BookableItemRepository items;
    private final UserRepository users;
    private final Map<Integer, Transaction> store = new LinkedHashMap<>();
    private int sequence = 0;

    public InMemoryTransactionRepository(BookableItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    @Override
    public Optional<Transaction> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Transaction> findByBuyer(int buyerId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : store.values()) {
            if (tx.getBuyer().getId() == buyerId) {
                result.add(tx);
            }
        }
        return result;
    }

    @Override
    public List<Transaction> findBySeller(int sellerId) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction tx : store.values()) {
            if (tx.getSeller().getId() == sellerId) {
                result.add(tx);
            }
        }
        return result;
    }

    @Override
    public int createBooking(int itemId, int buyerId) {
        BookableItem item = items.findById(itemId)
                .orElseThrow(() -> new PrevoException("Barang ID " + itemId + " tidak ditemukan."));
        User buyer = users.findById(buyerId)
                .orElseThrow(() -> new PrevoException("Pembeli ID " + buyerId + " tidak ditemukan."));
        if (!item.canBeBooked()) {
            throw new PrevoException("Barang tidak tersedia untuk dibooking.");
        }
        if (item.getSeller().getId() == buyerId) {
            throw new PrevoException("Penjual tidak dapat membooking barang miliknya sendiri.");
        }
        int id = ++sequence;
        items.updateStatus(itemId, ItemStatus.BOOKING);
        BookableItem bookedItem = items.findById(itemId).orElse(item);
        Transaction tx = new Transaction(
                id,
                bookedItem,
                buyer,
                bookedItem.getSeller(),
                TransactionStatus.PENDING,
                bookedItem.getPrice(),
                "",
                null,
                null,
                Instant.now().plus(24, ChronoUnit.HOURS));
        store.put(id, tx);
        return id;
    }

    @Override
    public void saveDeal(int txId, int sellerId, long agreedPrice, String location, Instant meetupTime) {
        Transaction tx = requireTx(txId);
        if (tx.getSeller().getId() != sellerId) {
            throw new PrevoException("Hanya penjual yang dapat memperbarui kesepakatan transaksi.");
        }
        Instant nextExpiry = meetupTime != null
                ? meetupTime.plus(24, ChronoUnit.HOURS)
                : tx.getExpiresAt();
        String nextLocation = (location != null && !location.isBlank()) ? location : tx.getMeetupLocation();
        Instant nextMeetup = meetupTime != null ? meetupTime : tx.getMeetupTime();

        store.put(txId, new Transaction(
                tx.getId(),
                tx.getItem(),
                tx.getBuyer(),
                tx.getSeller(),
                tx.getStatus(),
                agreedPrice,
                nextLocation,
                nextMeetup,
                tx.getSellerConfirmedAt(),
                nextExpiry));
    }

    @Override
    public void disableExpiry(int txId, int sellerId) {
        Transaction tx = requireTx(txId);
        if (tx.getSeller().getId() != sellerId) {
            throw new PrevoException("Hanya penjual yang dapat mengunci deal transaksi.");
        }
        store.put(txId, new Transaction(
                tx.getId(),
                tx.getItem(),
                tx.getBuyer(),
                tx.getSeller(),
                tx.getStatus(),
                tx.getAgreedPrice(),
                tx.getMeetupLocation(),
                tx.getMeetupTime(),
                tx.getSellerConfirmedAt(),
                null));
    }

    @Override
    public void confirmHandover(int txId, int sellerId) {
        Transaction tx = requireTx(txId);
        if (tx.getSeller().getId() != sellerId) {
            throw new PrevoException("Hanya penjual yang dapat mengonfirmasi serah terima barang.");
        }
        store.put(txId, new Transaction(
                tx.getId(),
                tx.getItem(),
                tx.getBuyer(),
                tx.getSeller(),
                tx.getStatus(),
                tx.getAgreedPrice(),
                tx.getMeetupLocation(),
                tx.getMeetupTime(),
                Instant.now(),
                null));
    }

    @Override
    public void complete(int txId, int actorId) {
        Transaction tx = requireTx(txId);
        if (tx.getBuyer().getId() != actorId) {
            throw new PrevoException("Hanya pembeli yang dapat menyelesaikan transaksi.");
        }
        items.updateStatus(tx.getItem().getId(), ItemStatus.TERJUAL);
        BookableItem soldItem = items.findById(tx.getItem().getId()).orElse(tx.getItem());
        store.put(txId, new Transaction(
                tx.getId(),
                soldItem,
                tx.getBuyer(),
                tx.getSeller(),
                TransactionStatus.SELESAI,
                tx.getAgreedPrice(),
                tx.getMeetupLocation(),
                tx.getMeetupTime(),
                tx.getSellerConfirmedAt(),
                null));
    }

    @Override
    public void cancel(int txId, int actorId, String reason) {
        Transaction tx = requireTx(txId);
        if (tx.getBuyer().getId() != actorId && tx.getSeller().getId() != actorId) {
            throw new PrevoException("Anda tidak berhak membatalkan transaksi ini.");
        }
        items.updateStatus(tx.getItem().getId(), ItemStatus.TERSEDIA);
        BookableItem releasedItem = items.findById(tx.getItem().getId()).orElse(tx.getItem());
        store.put(txId, new Transaction(
                tx.getId(),
                releasedItem,
                tx.getBuyer(),
                tx.getSeller(),
                TransactionStatus.DIBATALKAN,
                tx.getAgreedPrice(),
                tx.getMeetupLocation(),
                tx.getMeetupTime(),
                tx.getSellerConfirmedAt(),
                null));
    }

    private Transaction requireTx(int txId) {
        Transaction tx = store.get(txId);
        if (tx == null) {
            throw new PrevoException("Transaksi ID " + txId + " tidak ditemukan.");
        }
        return tx;
    }
}
