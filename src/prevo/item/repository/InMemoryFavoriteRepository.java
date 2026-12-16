package prevo.item.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import prevo.item.entity.Item;

/**
 * Implementasi FavoriteRepository di memori.
 */
public class InMemoryFavoriteRepository implements FavoriteRepository {
    private final Map<Integer, Set<Integer>> favoritesByUser = new LinkedHashMap<>();
    private final ItemRepository items;

    public InMemoryFavoriteRepository(ItemRepository items) {
        this.items = items;
    }

    @Override
    public boolean isFavorited(int userId, int itemId) {
        Set<Integer> set = favoritesByUser.get(userId);
        return set != null && set.contains(itemId);
    }

    @Override
    public void add(int userId, int itemId) {
        favoritesByUser.computeIfAbsent(userId, k -> new LinkedHashSet<>()).add(itemId);
    }

    @Override
    public void remove(int userId, int itemId) {
        Set<Integer> set = favoritesByUser.get(userId);
        if (set != null) {
            set.remove(itemId);
        }
    }

    @Override
    public List<Item> findItemsFavoritedBy(int userId) {
        Set<Integer> set = favoritesByUser.get(userId);
        if (set == null) {
            return List.of();
        }
        List<Item> result = new ArrayList<>();
        for (int itemId : set) {
            items.findById(itemId)
                 .filter(item -> !item.isDeleted())
                 .ifPresent(result::add);
        }
        return result;
    }
}
