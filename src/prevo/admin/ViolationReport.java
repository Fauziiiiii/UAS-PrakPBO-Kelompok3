package prevo.admin;

import prevo.auth.User;
import prevo.core.enums.ReportStatus;

public class ViolationReport {

    private final int id;
    private final User reporter;
    private final ModeratableItem item;
    private final String reason;
    private final String description;
    private final ReportStatus status;
    private final User handledBy;
    private final String adminNote;

    public ViolationReport(
            int id,
            User reporter,
            ModeratableItem item,
            String reason,
            String description,
            ReportStatus status,
            User handledBy,
            String adminNote) {
        this.id = id;
        this.reporter = reporter;
        this.item = item;
        this.reason = reason;
        this.description = description == null ? "" : description;
        this.status = status;
        this.handledBy = handledBy;
        this.adminNote = adminNote;
    }

    public int getId() {
        return id;
    }

    public User getReporter() {
        return reporter;
    }

    public ModeratableItem getItem() {
        return item;
    }

    public String getReason() {
        return reason;
    }

    public String getDescription() {
        return description;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public User getHandledBy() {
        return handledBy;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public boolean isOpen() {
        return status == ReportStatus.PENDING;
    }
}
