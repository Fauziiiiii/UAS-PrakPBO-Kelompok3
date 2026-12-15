package prevo.item.entity;

import java.util.Set;

/**
 * Entitas Barang (abstract).
 * Class induk hierarki barang. Perilaku yang berbeda menurut kondisi
 * (kode, urutan tampil, label badge, label form) di-override oleh subclass
 * di package prevo.item.types. Entitas ini tidak memuat query SQL.
 */
public abstract class Item implements Cloneable {
    public static final String STATUS_PENDING   = "menunggu_persetujuan";
    public static final String STATUS_AVAILABLE = "tersedia";
    public static final String STATUS_BOOKING   = "booking";
    public static final String STATUS_SOLD      = "terjual";
    public static final String STATUS_REJECTED  = "ditolak";
    public static final String STATUS_DELETED   = "dihapus";

    private static final Set<String> NON_EDITABLE_STATUSES = Set.of(
        STATUS_SOLD, STATUS_DELETED, STATUS_BOOKING
    );

    private Integer id;
    private final int sellerId;
    private final Category category;
    private final String title;
    private final String description;
    private final double price;
    private String status;
    private final String locationInfo;
    private final String imageUrl;
    private String rejectionReason;
    private final String createdAt;
    private SellerInfo seller;

    protected Item(
        Integer id,
        int sellerId,
        Category category,
        String title,
        String description,
        double price,
        String status,
        String locationInfo,
        String imageUrl,
        String rejectionReason,
        String createdAt,
        SellerInfo seller
    ) {
        this.id = id;
        this.sellerId = sellerId;
        this.category = category;
        this.title = title;
        this.description = description;
        this.price = price;
        this.status = status;
        this.locationInfo = locationInfo;
        this.imageUrl = imageUrl;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
        this.seller = seller;
    }

    // ---------- Perilaku yang berbeda per kondisi (polimorfisme) ----------

    /** Kode kondisi sesuai enum item_condition. */
    public abstract String getConditionCode();

    /** Urutan tampil pada dropdown pilihan kondisi. */
    public abstract int getDisplayOrder();

    /** Label singkat kondisi untuk badge dan dropdown filter/edit. */
    public abstract String getConditionLabel();

    /** Label panjang kondisi untuk dropdown form pasang iklan. */
    public abstract String getFormLabel();

    // ---------- Getter ----------

    public Integer getId() { return id; }
    public int getSellerId() { return sellerId; }
    public Category getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
    public String getLocationInfo() { return locationInfo; }
    public String getImageUrl() { return imageUrl; }
    public String getRejectionReason() { return rejectionReason; }
    public String getCreatedAt() { return createdAt; }
    public SellerInfo getSeller() { return seller; }

    // ---------- Aturan domain barang ----------

    public boolean isOwnedBy(int userId) {
        return this.sellerId == userId;
    }

    public boolean isAvailable() { return STATUS_AVAILABLE.equals(status); }
    public boolean isBooked() { return STATUS_BOOKING.equals(status); }
    public boolean isSold() { return STATUS_SOLD.equals(status); }
    public boolean isRejected() { return STATUS_REJECTED.equals(status); }
    public boolean isPendingReview() { return STATUS_PENDING.equals(status); }
    public boolean isDeleted() { return STATUS_DELETED.equals(status); }

    /** Barang tampil di katalog publik hanya saat tersedia atau sedang dibooking. */
    public boolean isPubliclyListed() {
        return isAvailable() || isBooked();
    }

    /** Barang yang sudah terjual, dihapus, atau sedang dibooking tidak boleh diubah. */
    public boolean canBeEdited() {
        return !NON_EDITABLE_STATUSES.contains(status);
    }

    /** Barang yang sedang dibooking tidak boleh dihapus. */
    public boolean canBeDeleted() {
        return !STATUS_BOOKING.equals(status);
    }

    /** Salinan barang dengan status baru (entitas immutable). */
    public Item withStatus(String newStatus) {
        try {
            Item copy = (Item) super.clone();
            copy.status = newStatus;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /** Salinan barang dengan alasan penolakan baru (saat ditolak admin). */
    public Item withRejectionReason(String reason) {
        try {
            Item copy = (Item) super.clone();
            copy.rejectionReason = reason;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /** Salinan barang dengan ID yang ditetapkan oleh repository. */
    public Item withId(int newId) {
        try {
            Item copy = (Item) super.clone();
            copy.id = newId;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /** Salinan barang dengan informasi penjual terpasang. */
    public Item withSeller(SellerInfo sellerInfo) {
        try {
            Item copy = (Item) super.clone();
            copy.seller = sellerInfo;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
