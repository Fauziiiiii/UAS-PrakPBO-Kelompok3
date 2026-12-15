package prevo.transaction;

import java.util.List;
import java.util.Optional;
import prevo.core.enums.ItemStatus;

public interface BookableItemRepository {

    Optional<BookableItem> findById(int itemId);

    List<BookableItem> findAllAvailable();

    void updateStatus(int itemId, ItemStatus status);
}
