package prevo.item.service;

import java.util.List;
import java.util.Optional;
import prevo.item.entity.CatalogFilter;
import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.ItemFactory;
import prevo.item.repository.CategoryRepository;
import prevo.item.repository.CodLocationRepository;
import prevo.item.repository.ItemPersistenceException;
import prevo.item.repository.ItemRepository;
import prevo.item.storage.ItemPhotoStorage;
import prevo.item.storage.ItemPhotoStorage.PhotoStoreResult;

/**
 * Service Pengelolaan & Katalog Barang.
 * Berisi logika bisnis barang saja. Semua akses data dan penyimpanan file
 * diterima lewat constructor dalam bentuk interface (DIP), tanpa query SQL.
 */
public class ItemService {
    private final ItemRepository items;
    private final CategoryRepository categories;
    private final CodLocationRepository locations;
    private final ItemPhotoStorage photos;
    private final ItemFactory factory;

    public ItemService(
        ItemRepository items,
        CategoryRepository categories,
        CodLocationRepository locations,
        ItemPhotoStorage photos,
        ItemFactory factory
    ) {
        this.items = items;
        this.categories = categories;
        this.locations = locations;
        this.photos = photos;
        this.factory = factory;
    }

    // ---------- Katalog & detail ----------

    public List<Item> getCatalogItems(Integer categoryId, String conditionCode, String searchTerm, String sort) {
        CatalogFilter filter = CatalogFilter.fromInput(categoryId, conditionCode, searchTerm, sort, factory);
        return items.findCatalog(filter);
    }

    public List<Item> getCatalogItems() {
        return getCatalogItems(null, null, null, CatalogFilter.SORT_NEWEST);
    }

    public Optional<Item> getItemDetail(int itemId) {
        return items.findById(itemId);
    }

    public List<Item> getSellerItems(int sellerId) {
        return items.findBySeller(sellerId);
    }

    public List<Item> getActiveItemsBySeller(int sellerId) {
        return items.findActiveBySeller(sellerId);
    }

    // ---------- Data pendukung form & filter ----------

    public List<Category> getCategories() {
        return categories.findAllWithActiveCount();
    }

    public List<String> getActiveLocations() {
        return locations.findActiveLocations();
    }

    /**
     * Pilihan kondisi untuk menu/dropdown. Dibangun dari jenis Item yang terdaftar,
     * sehingga jenis baru otomatis muncul tanpa mengubah service maupun CLI.
     */
    public List<Item> getConditionOptions() {
        return factory.getConditionOptions();
    }

    // ---------- Tambah, ubah, hapus ----------

    public ServiceResult createItem(
        int sellerId,
        int categoryId,
        String title,
        String description,
        double price,
        String conditionCode,
        String locationInfo,
        String photoSourcePath
    ) {
        String cleanTitle = trimOrNull(title);
        String cleanDesc = trimOrNull(description);
        String cleanCondition = trimOrNull(conditionCode);
        String cleanLocation = trimOrNull(locationInfo);

        if (!isComplete(cleanTitle, cleanDesc, categoryId, price, cleanCondition)) {
            return ServiceResult.fail("Mohon lengkapi seluruh informasi barang dengan benar.");
        }
        if (!factory.supports(cleanCondition)) {
            return ServiceResult.fail("Kondisi barang tidak valid.");
        }

        Optional<Category> category = categories.findById(categoryId);
        if (category.isEmpty()) {
            return ServiceResult.fail("Kategori barang tidak valid.");
        }

        String imageUrl = null;
        if (photoSourcePath != null && !photoSourcePath.isBlank()) {
            PhotoStoreResult upload = photos.store(photoSourcePath);
            if (!upload.isSuccess()) {
                return ServiceResult.fail(upload.getError());
            }
            imageUrl = upload.getStoredPath();
        }

        Item item = factory.createNew(
            cleanCondition, sellerId, category.get(), cleanTitle, cleanDesc, price, cleanLocation, imageUrl
        );

        try {
            return ServiceResult.created(items.save(item));
        } catch (ItemPersistenceException e) {
            return ServiceResult.fail("Gagal menyimpan barang: " + e.getMessage());
        }
    }

    public ServiceResult updateItem(
        int itemId,
        int sellerId,
        int categoryId,
        String title,
        String description,
        double price,
        String conditionCode,
        String locationInfo,
        String photoSourcePath
    ) {
        Optional<Item> found = items.findById(itemId);
        if (found.isEmpty() || !found.get().isOwnedBy(sellerId)) {
            return ServiceResult.fail("Anda tidak memiliki hak akses untuk mengedit barang ini.");
        }
        Item current = found.get();
        if (!current.canBeEdited()) {
            return ServiceResult.fail("Saat ini barang tidak dapat diubah.");
        }

        String cleanTitle = trimOrNull(title);
        String cleanDesc = trimOrNull(description);
        String cleanCondition = trimOrNull(conditionCode);
        String cleanLocation = trimOrNull(locationInfo);

        if (!isComplete(cleanTitle, cleanDesc, categoryId, price, cleanCondition)) {
            return ServiceResult.fail("Mohon lengkapi seluruh kolom wajib.");
        }
        if (!factory.supports(cleanCondition)) {
            return ServiceResult.fail("Kondisi barang tidak valid.");
        }

        Optional<Category> category = categories.findById(categoryId);
        if (category.isEmpty()) {
            return ServiceResult.fail("Kategori barang tidak valid.");
        }

        String imageUrl = current.getImageUrl();
        if (photoSourcePath != null && !photoSourcePath.isBlank()) {
            PhotoStoreResult upload = photos.store(photoSourcePath);
            if (!upload.isSuccess()) {
                return ServiceResult.fail(upload.getError());
            }
            imageUrl = upload.getStoredPath();
        }

        Item revised = factory.createRevision(
            current, cleanCondition, category.get(), cleanTitle, cleanDesc, price, cleanLocation, imageUrl
        );

        try {
            items.save(revised);
            return ServiceResult.updated(revised.getStatus());
        } catch (ItemPersistenceException e) {
            return ServiceResult.fail("Gagal memperbarui barang: " + e.getMessage());
        }
    }

    public ServiceResult deleteItem(int itemId, int sellerId) {
        Optional<Item> found = items.findById(itemId);
        if (found.isEmpty() || !found.get().isOwnedBy(sellerId)) {
            return ServiceResult.fail("Anda tidak memiliki hak akses untuk menghapus barang ini.");
        }
        if (!found.get().canBeDeleted()) {
            return ServiceResult.fail("Barang yang sedang dalam proses booking tidak dapat dihapus. Batalkan booking terlebih dahulu.");
        }

        try {
            if (!items.softDelete(itemId, sellerId)) {
                return ServiceResult.fail("Gagal menghapus barang.");
            }
            return ServiceResult.ok();
        } catch (ItemPersistenceException e) {
            return ServiceResult.fail("Gagal menghapus barang: " + e.getMessage());
        }
    }

    private static boolean isComplete(String title, String description, int categoryId, double price, String condition) {
        return title != null && !title.isBlank()
            && description != null && !description.isBlank()
            && categoryId > 0
            && price >= 0
            && condition != null && !condition.isBlank();
    }

    private static String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
