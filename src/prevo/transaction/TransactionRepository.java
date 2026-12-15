package prevo.transaction;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Optional<Transaction> findById(int id);

    List<Transaction> findByBuyer(int buyerId);

    List<Transaction> findBySeller(int sellerId);

    int createBooking(int itemId, int buyerId);

    void saveDeal(int txId, int sellerId, long agreedPrice, String location, Instant meetupTime);

    void disableExpiry(int txId, int sellerId);

    void confirmHandover(int txId, int sellerId);

    void complete(int txId, int actorId);

    void cancel(int txId, int actorId, String reason);
}
