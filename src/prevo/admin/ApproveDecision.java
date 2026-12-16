package prevo.admin;

import prevo.core.enums.ItemStatus;

public class ApproveDecision extends ModerationDecision {

    @Override
    public String getDecisionLabel() {
        return "Setujui";
    }

    @Override
    public ItemStatus getResultingStatus() {
        return ItemStatus.TERSEDIA;
    }

    @Override
    public boolean requiresNote() {
        return false;
    }
}
