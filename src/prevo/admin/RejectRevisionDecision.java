package prevo.admin;

import prevo.core.enums.ItemStatus;

public class RejectRevisionDecision extends ModerationDecision {

    @Override
    public String getDecisionLabel() {
        return "Minta Revisi";
    }

    @Override
    public ItemStatus getResultingStatus() {
        return ItemStatus.DITOLAK;
    }

    @Override
    public boolean requiresNote() {
        return true;
    }
}
