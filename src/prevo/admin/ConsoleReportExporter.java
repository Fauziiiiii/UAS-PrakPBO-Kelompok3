package prevo.admin;

import java.util.List;

public class ConsoleReportExporter implements ReportExporter {

    @Override
    public String getFormatName() {
        return "Tabel Konsol";
    }

    @Override
    public String export(List<ViolationReport> reports) {
        if (reports.isEmpty()) {
            return "(Belum ada laporan pelanggaran.)";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== DAFTAR LAPORAN PELANGGARAN ===\n");
        for (ViolationReport r : reports) {
            sb.append(String.format("#%d | [%s] Barang: %s | Pelapor: %s | Alasan: %s",
                    r.getId(),
                    r.getStatus(),
                    r.getItem().getTitle(),
                    r.getReporter().getName(),
                    r.getReason()));
            if (r.getAdminNote() != null && !r.getAdminNote().isBlank()) {
                sb.append(" | Catatan: ").append(r.getAdminNote());
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
