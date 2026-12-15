package prevo.transaction;

import java.time.Instant;
import prevo.auth.User;
import prevo.core.enums.TransactionStatus;

public class Transaction {

    private final int id;
    private final BookableItem item;
    private final User buyer;
    private final User seller;
    private final TransactionStatus status;
    private final long agreedPrice;
    private final String meetupLocation;
    private final Instant meetupTime;
    private final Instant sellerConfirmedAt;
    private final Instant expiresAt;
    private final TransactionState state;

    public Transaction(
            int id,
            BookableItem item,
            User buyer,
            User seller,
            TransactionStatus status,
            long agreedPrice,
            String meetupLocation,
            Instant meetupTime,
            Instant sellerConfirmedAt,
            Instant expiresAt) {
        this.id = id;
        this.item = item;
        this.buyer = buyer;
        this.seller = seller;
        this.status = status;
        this.agreedPrice = agreedPrice;
        this.meetupLocation = meetupLocation == null ? "" : meetupLocation;
        this.meetupTime = meetupTime;
        this.sellerConfirmedAt = sellerConfirmedAt;
        this.expiresAt = expiresAt;
        this.state = TransactionState.from(status, sellerConfirmedAt != null, expiresAt == null);
    }

    public int getId() {
        return id;
    }

    public BookableItem getItem() {
        return item;
    }

    public User getBuyer() {
        return buyer;
    }

    public User getSeller() {
        return seller;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public long getAgreedPrice() {
        return agreedPrice;
    }

    public String getMeetupLocation() {
        return meetupLocation;
    }

    public Instant getMeetupTime() {
        return meetupTime;
    }

    public Instant getSellerConfirmedAt() {
        return sellerConfirmedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public TransactionState getState() {
        return state;
    }

    public boolean isExpired(Instant now) {
        if (now == null || !state.isExpirable() || expiresAt == null) {
            return false;
        }
        return now.isAfter(expiresAt);
    }
}
