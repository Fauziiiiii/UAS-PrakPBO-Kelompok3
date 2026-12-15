package prevo.transaction;

public class HandoverConfirmedState extends TransactionState {

    @Override
    public String getStatusLabel() {
        return "Barang Diserahkan";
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
        return true;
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
