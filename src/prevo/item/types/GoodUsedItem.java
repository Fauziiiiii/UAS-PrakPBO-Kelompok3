package prevo.item.types;

import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.SellerInfo;

/**
 * Barang bekas yang masih berfungsi normal.
 */
public class GoodUsedItem extends Item {
    public GoodUsedItem(
        Integer id, int sellerId, Category category, String title, String description,
        double price, String status, String locationInfo, String imageUrl,
        String rejectionReason, String createdAt, SellerInfo seller
    ) {
        super(id, sellerId, category, title, description, price, status,
              locationInfo, imageUrl, rejectionReason, createdAt, seller);
    }

    @Override
    public String getConditionCode() {
        return "bekas_baik";
    }

    @Override
    public int getDisplayOrder() {
        return 20;
    }

    @Override
    public String getConditionLabel() {
        return "Bekas Baik";
    }

    @Override
    public String getFormLabel() {
        return "Bekas Baik (Fungsi Normal)";
    }
}
