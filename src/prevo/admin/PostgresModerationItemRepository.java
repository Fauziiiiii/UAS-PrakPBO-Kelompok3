package prevo.admin;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.config.DBHelper;
import prevo.core.enums.ItemStatus;

public class PostgresModerationItemRepository implements ModerationItemRepository {

    private static final String SQL_BASE = """
            SELECT id, seller_id, title, price, status::text AS status, rejection_reason
            FROM items
            """;

    private static final String SQL_FIND_BY_ID = SQL_BASE + " WHERE id = ?";
    private static final String SQL_FIND_PENDING = SQL_BASE
            + " WHERE status = 'menunggu_persetujuan'::item_status ORDER BY id";
    private static final String SQL_UPDATE_STATUS = """
            UPDATE items
            SET status = ?::item_status,
                rejection_reason = ?,
                updated_at = NOW()
            WHERE id = ?
            """;

    private final UserRepository users;

    public PostgresModerationItemRepository(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<ModeratableItem> findById(int itemId) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca barang ID " + itemId, e);
        }
    }

    @Override
    public List<ModeratableItem> findPending() {
        List<ModeratableItem> result = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_PENDING);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(fromRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca daftar barang menunggu moderasi.", e);
        }
    }

    @Override
    public void updateStatus(int itemId, ItemStatus status, String rejectionReason) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status.name().toLowerCase(Locale.ROOT));
            if (rejectionReason == null || rejectionReason.isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, rejectionReason);
            }
            ps.setInt(3, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status barang ID " + itemId, e);
        }
    }

    private ModeratableItem fromRow(ResultSet rs) throws SQLException {
        int sellerId = rs.getInt("seller_id");
        User seller = users.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Penjual ID " + sellerId + " tidak ditemukan."));
        BigDecimal rawPrice = rs.getBigDecimal("price");
        long price = rawPrice == null ? 0L : rawPrice.longValue();
        ItemStatus status = ItemStatus.valueOf(rs.getString("status").toUpperCase(Locale.ROOT));
        return new ModeratableItem(
                rs.getInt("id"),
                seller,
                rs.getString("title"),
                price,
                status,
                rs.getString("rejection_reason"));
    }
}
