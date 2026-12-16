package prevo.admin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.core.PrevoException;
import prevo.core.enums.ItemStatus;

public class InMemoryModerationItemRepository implements ModerationItemRepository {

    private final Map<Integer, ModeratableItem> store = new LinkedHashMap<>();

    public InMemoryModerationItemRepository(UserRepository users) {
        User seller = users.findById(1)
                .orElseThrow(() -> new PrevoException("Data penjual awal (ID 1) tidak ditemukan."));

        store.put(1, new ModeratableItem(1, seller, "Buku Pemrograman Java OOP (Segel)", 95_000L, ItemStatus.TERSEDIA, null));
        store.put(2, new ModeratableItem(2, seller, "Kalkulator Casio fx-991EX", 240_000L, ItemStatus.TERSEDIA, null));
        store.put(3, new ModeratableItem(3, seller, "Mouse Wireless Logitech M331", 75_000L, ItemStatus.TERSEDIA, null));
        store.put(4, new ModeratableItem(4, seller, "Lampu Belajar LED Lipat", 65_000L, ItemStatus.MENUNGGU_PERSETUJUAN, null));
    }

    @Override
    public Optional<ModeratableItem> findById(int itemId) {
        return Optional.ofNullable(store.get(itemId));
    }

    @Override
    public List<ModeratableItem> findPending() {
        List<ModeratableItem> result = new ArrayList<>();
        for (ModeratableItem item : store.values()) {
            if (item.getStatus() == ItemStatus.MENUNGGU_PERSETUJUAN) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public void updateStatus(int itemId, ItemStatus status, String rejectionReason) {
        ModeratableItem current = store.get(itemId);
        if (current != null) {
            store.put(itemId, new ModeratableItem(
                    current.getId(),
                    current.getSeller(),
                    current.getTitle(),
                    current.getPrice(),
                    status,
                    rejectionReason));
        }
    }
}
