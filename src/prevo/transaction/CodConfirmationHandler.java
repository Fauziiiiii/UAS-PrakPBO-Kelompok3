package prevo.transaction;

import prevo.auth.User;

public interface CodConfirmationHandler {

    String getStageLabel();

    void confirm(Transaction tx, User actor, TransactionRepository repository);
}
