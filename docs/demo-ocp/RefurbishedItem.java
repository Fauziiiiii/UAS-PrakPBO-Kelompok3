package prevo.item.types;

import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.SellerInfo;

/**
 * DEMO OCP: jenis barang baru "Rekondisi".
 * Cara demo: salin file ini ke src/prevo/item/types/ lalu kompilasi ulang dan jalankan CLI.
 * Tidak ada class lain yang diubah: menu pilihan kondisi, filter katalog,
 * tampilan detail, dan validasi ItemService langsung mengenali jenis baru ini.
 */
public class RefurbishedItem extends Item {
    public RefurbishedItem(
        Integer id, int sellerId, Category category, String title, String description,
        double price, String status, String locationInfo, String imageUrl,
        String rejectionReason, String createdAt, SellerInfo seller
    ) {
        super(id, sellerId, category, title, description, price, status,
              locationInfo, imageUrl, rejectionReason, createdAt, seller);
    }

    @Override
    public String getConditionCode() {
        return "rekondisi";
    }

    @Override
    public int getDisplayOrder() {
        return 25; // tampil di antara "Bekas Baik" (20) dan "Bekas / Minus" (30)
    }

    @Override
    public String getConditionLabel() {
        return "Rekondisi";
    }

    @Override
    public String getFormLabel() {
        return "Rekondisi (Sudah Diperbaiki)";
    }
}
