package prevo.admin;

import java.util.List;

public interface ReportExporter {

    String getFormatName();

    String export(List<ViolationReport> reports);
}
