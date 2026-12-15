package prevo.transaction;

import prevo.auth.User;
import prevo.core.PrevoException;

public class SellerHandoverHandler implements CodConfirmationHandler {

    @Override
    public String getStageLabel() {
        return "Konfirmasi Serah Terima Penjual";
    }

    @Override
    public void confirm(Transaction tx, User actor, TransactionRepository repository) {
        if (actor == null || tx.getSeller().getId() != actor.getId()) {
            throw new PrevoException("Hanya penjual yang dapat mengonfirmasi serah terima barang.");
        }
        if (!tx.getState().canSellerConfirm()) {
            throw new PrevoException(
                    "Serah terima penjual tidak diizinkan pada state: " + tx.getState().getStatusLabel());
        }
        repository.confirmHandover(tx.getId(), actor.getId());
    }
}
