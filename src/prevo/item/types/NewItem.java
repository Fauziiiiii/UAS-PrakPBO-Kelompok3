package prevo.item.types;

import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.SellerInfo;

/**
 * Barang berkondisi baru (belum pernah dipakai).
 */
public class NewItem extends Item {
    public NewItem(
        Integer id, int sellerId, Category category, String title, String description,
        double price, String status, String locationInfo, String imageUrl,
        String rejectionReason, String createdAt, SellerInfo seller
    ) {
        super(id, sellerId, category, title, description, price, status,
              locationInfo, imageUrl, rejectionReason, createdAt, seller);
    }

    @Override
    public String getConditionCode() {
        return "baru";
    }

    @Override
    public int getDisplayOrder() {
        return 10;
    }

    @Override
    public String getConditionLabel() {
        return "Baru";
    }

    @Override
    public String getFormLabel() {
        return "Baru (Belum Pernah Dipakai)";
    }
}
