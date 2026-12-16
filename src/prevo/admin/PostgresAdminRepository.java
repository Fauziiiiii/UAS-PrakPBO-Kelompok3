package prevo.admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.config.DBHelper;
import prevo.core.enums.ReportStatus;

public class PostgresAdminRepository implements AdminRepository {

    private static final String SQL_BASE_SELECT = """
            SELECT id, reporter_id, item_id, reason, description,
                   status::text AS status, handled_by, admin_note
            FROM reports
            """;

    private static final String SQL_FIND_ALL = SQL_BASE_SELECT + " ORDER BY id DESC";
    private static final String SQL_FIND_BY_STATUS = SQL_BASE_SELECT + " WHERE status = ?::report_status ORDER BY id DESC";
    private static final String SQL_FIND_BY_ID = SQL_BASE_SELECT + " WHERE id = ?";
    private static final String SQL_INSERT = """
            INSERT INTO reports (reporter_id, item_id, reason, description, status)
            VALUES (?, ?, ?, ?, ?::report_status)
            RETURNING id
            """;
    private static final String SQL_UPDATE_DECISION = """
            UPDATE reports
            SET status = ?::report_status,
                handled_by = ?,
                admin_note = ?,
                handled_at = NOW()
            WHERE id = ?
            """;

    private final ModerationItemRepository items;
    private final UserRepository users;

    public PostgresAdminRepository(ModerationItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    @Override
    public List<ViolationReport> findReports(ReportStatus status) {
        List<ViolationReport> result = new ArrayList<>();
        String sql = status == null ? SQL_FIND_ALL : SQL_FIND_BY_STATUS;
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (status != null) {
                ps.setString(1, status.name().toLowerCase(Locale.ROOT));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca daftar laporan pelanggaran.", e);
        }
    }

    @Override
    public Optional<ViolationReport> findReportById(int id) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca laporan berdasarkan ID.", e);
        }
    }

    @Override
    public int saveReport(ViolationReport report) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, report.getReporter().getId());
            ps.setInt(2, report.getItem().getId());
            ps.setString(3, report.getReason());
            ps.setString(4, report.getDescription());
            ps.setString(5, report.getStatus().name().toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new RuntimeException("Insert laporan tidak mengembalikan ID.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan laporan pelanggaran.", e);
        }
    }

    @Override
    public void saveReportDecision(int reportId, ReportStatus status, int adminId, String note) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_DECISION)) {
            ps.setString(1, status.name().toLowerCase(Locale.ROOT));
            ps.setInt(2, adminId);
            ps.setString(3, note);
            ps.setInt(4, reportId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan keputusan laporan.", e);
        }
    }

    private ViolationReport fromRow(ResultSet rs) throws SQLException {
        int reporterId = rs.getInt("reporter_id");
        int itemId = rs.getInt("item_id");
        User reporter = users.findById(reporterId)
                .orElseThrow(() -> new RuntimeException("Pelapor ID " + reporterId + " tidak ditemukan."));
        ModeratableItem item = items.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Barang ID " + itemId + " tidak ditemukan."));

        int handledById = rs.getInt("handled_by");
        User handler = rs.wasNull() ? null : users.findById(handledById).orElse(null);

        return new ViolationReport(
                rs.getInt("id"),
                reporter,
                item,
                rs.getString("reason"),
                rs.getString("description"),
                ReportStatus.valueOf(rs.getString("status").toUpperCase(Locale.ROOT)),
                handler,
                rs.getString("admin_note"));
    }
}
