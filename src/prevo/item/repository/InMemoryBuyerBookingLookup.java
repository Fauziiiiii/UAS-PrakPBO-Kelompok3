package prevo.item.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi BuyerBookingLookup di memori untuk simulasi booking aktif pembeli.
 */
public class InMemoryBuyerBookingLookup implements BuyerBookingLookup {
    private final Map<String, BookingSummary> pendingBookings = new HashMap<>();

    public void registerPendingBooking(int itemId, int buyerId, int transactionId, double agreedPrice) {
        pendingBookings.put(key(itemId, buyerId), new BookingSummary(transactionId, "pending", agreedPrice));
    }

    @Override
    public Optional<BookingSummary> findPendingBooking(int itemId, int buyerId) {
        return Optional.ofNullable(pendingBookings.get(key(itemId, buyerId)));
    }

    private static String key(int itemId, int buyerId) {
        return itemId + ":" + buyerId;
    }
}
