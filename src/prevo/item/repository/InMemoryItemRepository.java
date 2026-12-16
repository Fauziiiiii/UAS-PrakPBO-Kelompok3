package prevo.item.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import prevo.item.entity.CatalogFilter;
import prevo.item.entity.Item;

/**
 * Implementasi ItemRepository di memori.
 * Dipakai untuk pengujian unit tanpa database dan mode CLI cepat.
 */
public class InMemoryItemRepository implements ItemRepository {
    private final Map<Integer, Item> items = new LinkedHashMap<>();
    private int nextId = 1;

    public InMemoryItemRepository() {
    }

    public InMemoryItemRepository(List<Item> initialItems) {
        for (Item item : initialItems) {
            save(item);
        }
    }

    @Override
    public Optional<Item> findById(int id) {
        Item item = items.get(id);
        if (item == null || item.isDeleted()) {
            return Optional.empty();
        }
        return Optional.of(item);
    }

    @Override
    public List<Item> findCatalog(CatalogFilter filter) {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (matchesFilter(item, filter)) {
                result.add(item);
            }
        }
        sortCatalog(result, filter.getSort());
        return result;
    }

    @Override
    public List<Item> findBySeller(int sellerId) {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (item.getSellerId() == sellerId && !item.isDeleted()) {
                result.add(item);
            }
        }
        result.sort((a, b) -> safeStr(b.getCreatedAt()).compareTo(safeStr(a.getCreatedAt())));
        return result;
    }

    @Override
    public List<Item> findActiveBySeller(int sellerId) {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (item.getSellerId() == sellerId && item.isPubliclyListed()) {
                result.add(item);
            }
        }
        result.sort((a, b) -> safeStr(b.getCreatedAt()).compareTo(safeStr(a.getCreatedAt())));
        return result;
    }

    @Override
    public int save(Item item) {
        Integer id = item.getId();
        if (id == null) {
            id = nextId;
            item = item.withId(id);
        }
        items.put(id, item);
        nextId = Math.max(nextId, id + 1);
        return id;
    }

    @Override
    public boolean softDelete(int id, int sellerId) {
        Item item = items.get(id);
        if (item == null || !item.isOwnedBy(sellerId)) {
            return false;
        }
        items.put(id, item.withStatus(Item.STATUS_DELETED));
        return true;
    }

    /** Dipakai helper admin CLI untuk melihat antrean moderasi. */
    public List<Item> findPendingModeration() {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (item.isPendingReview()) {
                result.add(item);
            }
        }
        return result;
    }

    /** Dipakai helper kategori/CLI untuk menghitung item tersedia. */
    public List<Item> findAllNonDeleted() {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.isDeleted()) {
                result.add(item);
            }
        }
        return result;
    }

    protected static boolean matchesFilter(Item item, CatalogFilter filter) {
        if (!item.isPubliclyListed()) {
            return false;
        }
        if (filter.getCategoryId() != null && item.getCategory().getId() != filter.getCategoryId()) {
            return false;
        }
        if (filter.getConditionCode() != null && !item.getConditionCode().equals(filter.getConditionCode())) {
            return false;
        }
        if (filter.getSearchTerm() != null) {
            String term = filter.getSearchTerm().toLowerCase(Locale.ROOT);
            String haystack = (safeStr(item.getTitle()) + " "
                + safeStr(item.getDescription()) + " "
                + safeStr(item.getCategory().getName()) + " "
                + safeStr(item.getLocationInfo())).toLowerCase(Locale.ROOT);
            if (!haystack.contains(term)) {
                return false;
            }
        }
        return true;
    }

    protected static void sortCatalog(List<Item> list, String sort) {
        list.sort(Comparator
            .comparing((Item i) -> i.isAvailable() ? 0 : 1)
            .thenComparing((a, b) -> {
                if (CatalogFilter.SORT_CHEAPEST.equals(sort)) {
                    int byPrice = Double.compare(a.getPrice(), b.getPrice());
                    if (byPrice != 0) return byPrice;
                } else if (CatalogFilter.SORT_PRICIEST.equals(sort)) {
                    int byPrice = Double.compare(b.getPrice(), a.getPrice());
                    if (byPrice != 0) return byPrice;
                }
                return safeStr(b.getCreatedAt()).compareTo(safeStr(a.getCreatedAt()));
            }));
    }

    private static String safeStr(String value) {
        return value != null ? value : "";
    }
}
