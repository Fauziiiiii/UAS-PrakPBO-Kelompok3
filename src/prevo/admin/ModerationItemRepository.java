package prevo.admin;

import java.util.List;
import java.util.Optional;
import prevo.core.enums.ItemStatus;

public interface ModerationItemRepository {

    Optional<ModeratableItem> findById(int itemId);

    List<ModeratableItem> findPending();

    void updateStatus(int itemId, ItemStatus status, String rejectionReason);
}
