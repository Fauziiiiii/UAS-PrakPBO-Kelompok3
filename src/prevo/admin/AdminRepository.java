package prevo.admin;

import java.util.List;
import java.util.Optional;
import prevo.core.enums.ReportStatus;

public interface AdminRepository {

    List<ViolationReport> findReports(ReportStatus status);

    Optional<ViolationReport> findReportById(int id);

    int saveReport(ViolationReport report);

    void saveReportDecision(int reportId, ReportStatus status, int adminId, String note);
}
