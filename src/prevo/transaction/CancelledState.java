package prevo.transaction;

public class CancelledState extends TransactionState {

    @Override
    public String getStatusLabel() {
        return "Dibatalkan";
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
        return false;
    }

    @Override
    public boolean isExpirable() {
        return false;
    }
}
