package prevo.transaction;

import prevo.auth.User;
import prevo.core.enums.ItemStatus;

public class BookableItem {

    private final int id;
    private final User seller;
    private final String title;
    private final long price;
    private final ItemStatus status;

    public BookableItem(int id, User seller, String title, long price, ItemStatus status) {
        this.id = id;
        this.seller = seller;
        this.title = title;
        this.price = price;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public User getSeller() {
        return seller;
    }

    public String getTitle() {
        return title;
    }

    public long getPrice() {
        return price;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public boolean canBeBooked() {
        return status == ItemStatus.TERSEDIA;
    }
}
