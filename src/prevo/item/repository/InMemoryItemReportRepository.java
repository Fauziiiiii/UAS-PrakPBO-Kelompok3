package prevo.item.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementasi ItemReportRepository di memori.
 */
public class InMemoryItemReportRepository implements ItemReportRepository {
    public static final class ReportRecord {
        private final int reporterId;
        private final int itemId;
        private final String reason;
        private final String description;

        public ReportRecord(int reporterId, int itemId, String reason, String description) {
            this.reporterId = reporterId;
            this.itemId = itemId;
            this.reason = reason;
            this.description = description;
        }

        public int getReporterId() { return reporterId; }
        public int getItemId() { return itemId; }
        public String getReason() { return reason; }
        public String getDescription() { return description; }
    }

    private final List<ReportRecord> reports = new ArrayList<>();

    @Override
    public void submit(int reporterId, int itemId, String reason, String description) {
        reports.add(new ReportRecord(reporterId, itemId, reason, description));
    }

    public List<ReportRecord> findAll() {
        return Collections.unmodifiableList(reports);
    }
}
