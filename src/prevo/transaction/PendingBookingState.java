package prevo.transaction;

public class PendingBookingState extends TransactionState {

    @Override
    public String getStatusLabel() {
        return "Booking Pending";
    }

    @Override
    public boolean canUpdateDeal() {
        return true;
    }

    @Override
    public boolean canSellerConfirm() {
        return true;
    }

    @Override
    public boolean canBuyerComplete() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return true;
    }

    @Override
    public boolean canReview() {
        return false;
    }

    @Override
    public boolean isExpirable() {
        return true;
    }
}
