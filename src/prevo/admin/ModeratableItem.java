package prevo.admin;

import prevo.auth.User;
import prevo.core.enums.ItemStatus;

public class ModeratableItem {

    private final int id;
    private final User seller;
    private final String title;
    private final long price;
    private final ItemStatus status;
    private final String rejectionReason;

    public ModeratableItem(
            int id,
            User seller,
            String title,
            long price,
            ItemStatus status,
            String rejectionReason) {
        this.id = id;
        this.seller = seller;
        this.title = title;
        this.price = price;
        this.status = status;
        this.rejectionReason = rejectionReason;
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

    public String getRejectionReason() {
        return rejectionReason;
    }
}
