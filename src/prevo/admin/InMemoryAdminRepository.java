package prevo.admin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.core.PrevoException;
import prevo.core.enums.ReportStatus;

public class InMemoryAdminRepository implements AdminRepository {

    private final UserRepository users;
    private final Map<Integer, ViolationReport> store = new LinkedHashMap<>();
    private int sequence = 0;

    public InMemoryAdminRepository(ModerationItemRepository items, UserRepository users) {
        this.users = users;
        Optional<User> reporterOpt = users.findById(2);
        Optional<ModeratableItem> itemOpt = items.findById(3);
        if (reporterOpt.isPresent() && itemOpt.isPresent()) {
            saveReport(new ViolationReport(
                    0,
                    reporterOpt.get(),
                    itemOpt.get(),
                    "Foto kurang jelas",
                    "Foto minus pada bagian scroll belum ditampilkan.",
                    ReportStatus.PENDING,
                    null,
                    null));
        }
    }

    @Override
    public List<ViolationReport> findReports(ReportStatus status) {
        List<ViolationReport> result = new ArrayList<>();
        for (ViolationReport r : store.values()) {
            if (status == null || r.getStatus() == status) {
                result.add(r);
            }
        }
        return result;
    }

    @Override
    public Optional<ViolationReport> findReportById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public int saveReport(ViolationReport report) {
        int id = report.getId() > 0 ? report.getId() : ++sequence;
        ViolationReport stored = new ViolationReport(
                id,
                report.getReporter(),
                report.getItem(),
                report.getReason(),
                report.getDescription(),
                report.getStatus(),
                report.getHandledBy(),
                report.getAdminNote());
        store.put(id, stored);
        return id;
    }

    @Override
    public void saveReportDecision(int reportId, ReportStatus status, int adminId, String note) {
        ViolationReport existing = store.get(reportId);
        if (existing == null) {
            throw new PrevoException("Laporan ID " + reportId + " tidak ditemukan.");
        }
        User admin = users.findById(adminId).orElse(null);
        ViolationReport updated = new ViolationReport(
                existing.getId(),
                existing.getReporter(),
                existing.getItem(),
                existing.getReason(),
                existing.getDescription(),
                status,
                admin,
                note);
        store.put(reportId, updated);
    }
}
