package prevo.item.repository;

import java.util.List;
import java.util.Optional;
import prevo.item.entity.CatalogFilter;
import prevo.item.entity.Item;

/**
 * Kontrak penyimpanan entitas Item (DIP).
 */
public interface ItemRepository {
    Optional<Item> findById(int id);

    List<Item> findCatalog(CatalogFilter filter);

    List<Item> findBySeller(int sellerId);

    List<Item> findActiveBySeller(int sellerId);

    int save(Item item);

    boolean softDelete(int id, int sellerId);
}
