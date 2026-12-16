package prevo.admin;

import java.util.List;

public class CsvReportExporter implements ReportExporter {

    @Override
    public String getFormatName() {
        return "CSV";
    }

    @Override
    public String export(List<ViolationReport> reports) {
        StringBuilder sb = new StringBuilder();
        sb.append("id,status,item_title,reporter_name,reason,admin_note\n");
        for (ViolationReport r : reports) {
            sb.append(r.getId()).append(',')
                    .append(escape(r.getStatus().name())).append(',')
                    .append(escape(r.getItem().getTitle())).append(',')
                    .append(escape(r.getReporter().getName())).append(',')
                    .append(escape(r.getReason())).append(',')
                    .append(escape(r.getAdminNote())).append('\n');
        }
        return sb.toString();
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        String clean = text.replace("\"", "\"\"");
        if (clean.contains(",") || clean.contains("\"") || clean.contains("\n")) {
            return "\"" + clean + "\"";
        }
        return clean;
    }
}
