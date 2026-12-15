package prevo.item.repository;

import java.util.List;
import prevo.item.entity.Item;

/**
 * Kontrak akses daftar barang favorit pengguna (DIP).
 */
public interface FavoriteRepository {
    boolean isFavorited(int userId, int itemId);

    void add(int userId, int itemId);

    void remove(int userId, int itemId);

    List<Item> findItemsFavoritedBy(int userId);
}
