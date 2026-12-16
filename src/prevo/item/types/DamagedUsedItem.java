package prevo.item.types;

import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.SellerInfo;

/**
 * Barang bekas dengan minus atau perlu servis.
 */
public class DamagedUsedItem extends Item {
    public DamagedUsedItem(
        Integer id, int sellerId, Category category, String title, String description,
        double price, String status, String locationInfo, String imageUrl,
        String rejectionReason, String createdAt, SellerInfo seller
    ) {
        super(id, sellerId, category, title, description, price, status,
              locationInfo, imageUrl, rejectionReason, createdAt, seller);
    }

    @Override
    public String getConditionCode() {
        return "bekas_rusak";
    }

    @Override
    public int getDisplayOrder() {
        return 30;
    }

    @Override
    public String getConditionLabel() {
        return "Bekas / Minus";
    }

    @Override
    public String getFormLabel() {
        return "Bekas / Minus (Perlu Servis)";
    }
}
