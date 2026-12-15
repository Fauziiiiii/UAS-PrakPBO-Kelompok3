package prevo.item.service;

import java.util.List;
import java.util.Optional;
import prevo.item.entity.Item;
import prevo.item.repository.BuyerBookingLookup;
import prevo.item.repository.BuyerBookingLookup.BookingSummary;
import prevo.item.repository.FavoriteRepository;
import prevo.item.repository.ItemPersistenceException;
import prevo.item.repository.ItemReportRepository;

/**
 * Service interaksi pengguna dengan barang (favorit, pelaporan, cek booking aktif).
 * Dipisah dari ItemService agar masing-masing service punya satu tanggung jawab (SRP).
 */
public class ItemInteractionService {
    private final FavoriteRepository favorites;
    private final ItemReportRepository reports;
    private final BuyerBookingLookup bookings;

    public ItemInteractionService(
        FavoriteRepository favorites,
        ItemReportRepository reports,
        BuyerBookingLookup bookings
    ) {
        this.favorites = favorites;
        this.reports = reports;
        this.bookings = bookings;
    }

    public boolean isFavorited(int userId, int itemId) {
        return favorites.isFavorited(userId, itemId);
    }

    /** @return true jika sekarang menjadi favorit, false jika dihapus dari favorit */
    public boolean toggleFavorite(int userId, int itemId) {
        if (favorites.isFavorited(userId, itemId)) {
            favorites.remove(userId, itemId);
            return false;
        }
        favorites.add(userId, itemId);
        return true;
    }

    public List<Item> getUserFavorites(int userId) {
        return favorites.findItemsFavoritedBy(userId);
    }

    public ServiceResult reportItem(int reporterId, int itemId, String reason, String description) {
        if (reason == null || reason.isBlank()) {
            return ServiceResult.fail("Alasan pelaporan wajib dipilih.");
        }
        try {
            reports.submit(reporterId, itemId, reason.trim(), description == null ? "" : description.trim());
            return ServiceResult.ok();
        } catch (ItemPersistenceException e) {
            return ServiceResult.fail("Gagal mengirim laporan: " + e.getMessage());
        }
    }

    public Optional<BookingSummary> getActiveBooking(int itemId, int buyerId) {
        return bookings.findPendingBooking(itemId, buyerId);
    }
}
