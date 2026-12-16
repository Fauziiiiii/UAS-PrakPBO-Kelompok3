package prevo.admin;

import prevo.core.enums.ItemStatus;

public class PermanentTakedownDecision extends ModerationDecision {

    @Override
    public String getDecisionLabel() {
        return "Takedown Permanen";
    }

    @Override
    public ItemStatus getResultingStatus() {
        return ItemStatus.DIHAPUS;
    }

    @Override
    public boolean requiresNote() {
        return true;
    }
}
