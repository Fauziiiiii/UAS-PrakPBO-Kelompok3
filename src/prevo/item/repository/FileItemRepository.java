package prevo.item.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import prevo.item.entity.CatalogFilter;
import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.ItemFactory;
import prevo.item.entity.SellerInfo;

/**
 * Implementor kedua ItemRepository: menyimpan data barang ke file lokal (TSV ter-encode).
 * Membuktikan interface ItemRepository memiliki >1 implementasi konkret yang bisa ditukar lewat DIP.
 */
public class FileItemRepository implements ItemRepository {
    private final Path storageFile;
    private final ItemFactory factory;
    private final CategoryRepository categories;
    private final MapSellerLookup sellerLookup;
    private final InMemoryItemRepository cache = new InMemoryItemRepository();

    @FunctionalInterface
    public interface MapSellerLookup {
        SellerInfo findSeller(int sellerId);
    }

    public FileItemRepository(Path storageFile, ItemFactory factory, CategoryRepository categories, MapSellerLookup sellerLookup) {
        this.storageFile = storageFile;
        this.factory = factory;
        this.categories = categories;
        this.sellerLookup = sellerLookup;
        loadFromFile();
    }

    @Override
    public Optional<Item> findById(int id) {
        return cache.findById(id);
    }

    @Override
    public List<Item> findCatalog(CatalogFilter filter) {
        return cache.findCatalog(filter);
    }

    @Override
    public List<Item> findBySeller(int sellerId) {
        return cache.findBySeller(sellerId);
    }

    @Override
    public List<Item> findActiveBySeller(int sellerId) {
        return cache.findActiveBySeller(sellerId);
    }

    @Override
    public int save(Item item) {
        int id = cache.save(item);
        persistToFile();
        return id;
    }

    @Override
    public boolean softDelete(int id, int sellerId) {
        boolean deleted = cache.softDelete(id, sellerId);
        if (deleted) {
            persistToFile();
        }
        return deleted;
    }

    private void loadFromFile() {
        if (!Files.exists(storageFile)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(storageFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) continue;
                String[] cols = line.split("\t", -1);
                if (cols.length < 11) continue;

                int id = Integer.parseInt(cols[0]);
                int sellerId = Integer.parseInt(cols[1]);
                int catId = Integer.parseInt(cols[2]);
                String condCode = decode(cols[3]);
                String title = decode(cols[4]);
                String desc = decode(cols[5]);
                double price = Double.parseDouble(cols[6]);
                String status = decode(cols[7]);
                String loc = cols[8].isEmpty() ? null : decode(cols[8]);
                String img = cols[9].isEmpty() ? null : decode(cols[9]);
                String rej = cols[10].isEmpty() ? null : decode(cols[10]);
                String createdAt = cols.length > 11 && !cols[11].isEmpty() ? decode(cols[11]) : null;

                if (!factory.supports(condCode)) continue;
                Category cat = categories.findById(catId).orElse(new Category(catId, "Lain-lain"));
                SellerInfo seller = sellerLookup != null ? sellerLookup.findSeller(sellerId) : null;
                cache.save(factory.createExisting(condCode, id, sellerId, cat, title, desc, price, status, loc, img, rej, createdAt, seller));
            }
        } catch (IOException | RuntimeException e) {
            throw new ItemPersistenceException("Gagal memuat file repository: " + e.getMessage(), e);
        }
    }

    private void persistToFile() {
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            List<String> lines = new ArrayList<>();
            for (Item item : cache.findAllNonDeleted()) {
                lines.add(String.join("\t",
                    String.valueOf(item.getId()),
                    String.valueOf(item.getSellerId()),
                    String.valueOf(item.getCategory().getId()),
                    encode(item.getConditionCode()),
                    encode(item.getTitle()),
                    encode(item.getDescription()),
                    String.valueOf(item.getPrice()),
                    encode(item.getStatus()),
                    item.getLocationInfo() == null ? "" : encode(item.getLocationInfo()),
                    item.getImageUrl() == null ? "" : encode(item.getImageUrl()),
                    item.getRejectionReason() == null ? "" : encode(item.getRejectionReason()),
                    item.getCreatedAt() == null ? "" : encode(item.getCreatedAt())
                ));
            }
            Files.write(storageFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ItemPersistenceException("Gagal menulis file repository: " + e.getMessage(), e);
        }
    }

    private static String encode(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String s) {
        return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8);
    }
}
