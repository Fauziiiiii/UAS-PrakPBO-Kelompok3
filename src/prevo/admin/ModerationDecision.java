package prevo.admin;

import prevo.core.enums.ItemStatus;

public abstract class ModerationDecision {

    public abstract String getDecisionLabel();

    public abstract ItemStatus getResultingStatus();

    public abstract boolean requiresNote();
}
