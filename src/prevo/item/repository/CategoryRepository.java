package prevo.item.repository;

import java.util.List;
import java.util.Optional;
import prevo.item.entity.Category;

/**
 * Kontrak akses data kategori barang (DIP).
 */
public interface CategoryRepository {
    List<Category> findAllWithActiveCount();

    Optional<Category> findById(int id);
}
