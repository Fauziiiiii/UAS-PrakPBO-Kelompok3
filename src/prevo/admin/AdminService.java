package prevo.admin;

import java.util.List;
import prevo.auth.User;
import prevo.core.PrevoException;
import prevo.core.enums.ReportStatus;

public class AdminService {

    private final AdminRepository adminRepo;
    private final ModerationItemRepository items;
    private final ReportExporter exporter;

    public AdminService(AdminRepository adminRepo, ModerationItemRepository items, ReportExporter exporter) {
        this.adminRepo = adminRepo;
        this.items = items;
        this.exporter = exporter;
    }

    public List<ModeratableItem> listPendingItems(User moderator) {
        requireModerator(moderator);
        return items.findPending();
    }

    public void decideItem(int itemId, ModerationDecision decision, User moderator, String note) {
        requireModerator(moderator);
        if (decision == null) {
            throw new PrevoException("Keputusan moderasi wajib dipilih.");
        }
        if (decision.requiresNote() && (note == null || note.isBlank())) {
            throw new PrevoException("Keputusan \"" + decision.getDecisionLabel() + "\" mewajibkan catatan.");
        }
        items.findById(itemId)
                .orElseThrow(() -> new PrevoException("Barang ID " + itemId + " tidak ditemukan."));
        String reason = decision.requiresNote() ? note.trim() : null;
        items.updateStatus(itemId, decision.getResultingStatus(), reason);
    }

    public int submitReport(User reporter, int itemId, String reason, String description) {
        if (reporter == null || !reporter.canTransact()) {
            throw new PrevoException("Hanya pengguna aktif yang dapat mengirim laporan.");
        }
        if (reason == null || reason.isBlank()) {
            throw new PrevoException("Alasan laporan wajib diisi.");
        }
        ModeratableItem item = items.findById(itemId)
                .orElseThrow(() -> new PrevoException("Barang ID " + itemId + " tidak ditemukan."));
        ViolationReport report = new ViolationReport(
                0,
                reporter,
                item,
                reason.trim(),
                description,
                ReportStatus.PENDING,
                null,
                null);
        return adminRepo.saveReport(report);
    }

    public List<ViolationReport> listReports(ReportStatus status, User moderator) {
        requireModerator(moderator);
        return adminRepo.findReports(status);
    }

    public void handleReport(int reportId, ReportStatus status, User moderator, String note) {
        requireModerator(moderator);
        if (status == null || status == ReportStatus.PENDING) {
            throw new PrevoException("Pilih status akhir laporan (DITANGANI atau DITOLAK).");
        }
        adminRepo.findReportById(reportId)
                .orElseThrow(() -> new PrevoException("Laporan ID " + reportId + " tidak ditemukan."));
        adminRepo.saveReportDecision(reportId, status, moderator.getId(), note == null ? "" : note.trim());
    }

    public String exportReports(ReportStatus status, User moderator) {
        return exportReports(status, moderator, this.exporter);
    }

    public String exportReports(ReportStatus status, User moderator, ReportExporter customExporter) {
        requireModerator(moderator);
        ReportExporter activeExporter = customExporter != null ? customExporter : this.exporter;
        return activeExporter.export(adminRepo.findReports(status));
    }

    private static void requireModerator(User actor) {
        if (actor == null || !actor.canModerate()) {
            throw new PrevoException("Akses ditolak: fitur ini khusus pengelola moderasi.");
        }
    }
}
