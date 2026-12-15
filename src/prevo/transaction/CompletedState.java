package prevo.transaction;

public class CompletedState extends TransactionState {

    @Override
    public String getStatusLabel() {
        return "Selesai";
    }

    @Override
    public boolean canUpdateDeal() {
        return false;
    }

    @Override
    public boolean canSellerConfirm() {
        return false;
    }

    @Override
    public boolean canBuyerComplete() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return false;
    }

    @Override
    public boolean canReview() {
        return true;
    }

    @Override
    public boolean isExpirable() {
        return false;
    }
}
