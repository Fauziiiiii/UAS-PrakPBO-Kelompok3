package prevo.item.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import prevo.item.entity.Category;
import prevo.item.entity.Item;

/**
 * Implementasi CategoryRepository di memori.
 * Dapat menghitung activeCount otomatis jika dihubungkan dengan daftar item.
 */
public class InMemoryCategoryRepository implements CategoryRepository {
    private final List<Category> categories;
    private final Supplier<List<Item>> itemSource;

    public InMemoryCategoryRepository(List<Category> categories) {
        this(categories, null);
    }

    public InMemoryCategoryRepository(List<Category> categories, Supplier<List<Item>> itemSource) {
        this.categories = new ArrayList<>(categories);
        this.itemSource = itemSource;
    }

    @Override
    public List<Category> findAllWithActiveCount() {
        if (itemSource == null) {
            return new ArrayList<>(categories);
        }
        Map<Integer, Integer> counts = new HashMap<>();
        for (Item item : itemSource.get()) {
            if (item.isAvailable()) {
                counts.merge(item.getCategory().getId(), 1, Integer::sum);
            }
        }
        List<Category> result = new ArrayList<>();
        for (Category cat : categories) {
            result.add(cat.withActiveCount(counts.getOrDefault(cat.getId(), 0)));
        }
        return result;
    }

    @Override
    public Optional<Category> findById(int id) {
        for (Category cat : categories) {
            if (cat.getId() == id) {
                return Optional.of(cat);
            }
        }
        return Optional.empty();
    }
}
