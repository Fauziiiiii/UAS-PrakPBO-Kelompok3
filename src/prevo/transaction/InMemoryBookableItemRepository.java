package prevo.transaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.core.PrevoException;
import prevo.core.enums.ItemStatus;

public class InMemoryBookableItemRepository implements BookableItemRepository {

    private final Map<Integer, BookableItem> store = new LinkedHashMap<>();

    public InMemoryBookableItemRepository(UserRepository users) {
        User seller = users.findById(1)
                .orElseThrow(() -> new PrevoException("Data penjual awal (ID 1) tidak ditemukan."));

        store.put(1, new BookableItem(1, seller, "Buku Pemrograman Java OOP (Segel)", 95_000L, ItemStatus.TERSEDIA));
        store.put(2, new BookableItem(2, seller, "Kalkulator Casio fx-991EX", 240_000L, ItemStatus.TERSEDIA));
        store.put(3, new BookableItem(3, seller, "Mouse Wireless Logitech M331", 75_000L, ItemStatus.TERSEDIA));
    }

    @Override
    public Optional<BookableItem> findById(int itemId) {
        return Optional.ofNullable(store.get(itemId));
    }

    @Override
    public List<BookableItem> findAllAvailable() {
        List<BookableItem> result = new ArrayList<>();
        for (BookableItem item : store.values()) {
            if (item.canBeBooked()) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public void updateStatus(int itemId, ItemStatus status) {
        BookableItem current = store.get(itemId);
        if (current != null) {
            store.put(itemId, new BookableItem(
                    current.getId(),
                    current.getSeller(),
                    current.getTitle(),
                    current.getPrice(),
                    status));
        }
    }
}
