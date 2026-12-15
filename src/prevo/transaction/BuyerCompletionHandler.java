package prevo.transaction;

import prevo.auth.User;
import prevo.core.PrevoException;

public class BuyerCompletionHandler implements CodConfirmationHandler {

    @Override
    public String getStageLabel() {
        return "Konfirmasi Penerimaan Pembeli";
    }

    @Override
    public void confirm(Transaction tx, User actor, TransactionRepository repository) {
        if (actor == null || tx.getBuyer().getId() != actor.getId()) {
            throw new PrevoException("Hanya pembeli yang dapat mengonfirmasi penerimaan barang.");
        }
        if (!tx.getState().canBuyerComplete()) {
            throw new PrevoException(
                    "Penyelesaian oleh pembeli tidak diizinkan pada state: " + tx.getState().getStatusLabel());
        }
        repository.complete(tx.getId(), actor.getId());
    }
}
