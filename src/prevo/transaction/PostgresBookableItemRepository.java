package prevo.transaction;

import java.math.BigDecimal;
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
import prevo.core.enums.ItemStatus;

public class PostgresBookableItemRepository implements BookableItemRepository {

    private static final String SQL_FIND_BY_ID = """
            SELECT id, seller_id, title, price, status::text AS status
            FROM items
            WHERE id = ?
            """;

    private static final String SQL_FIND_AVAILABLE = """
            SELECT id, seller_id, title, price, status::text AS status
            FROM items
            WHERE status = 'tersedia'::item_status
            ORDER BY id
            """;

    private static final String SQL_UPDATE_STATUS = """
            UPDATE items
            SET status = ?::item_status, updated_at = NOW()
            WHERE id = ?
            """;

    private final UserRepository users;

    public PostgresBookableItemRepository(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<BookableItem> findById(int itemId) {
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
    public List<BookableItem> findAllAvailable() {
        List<BookableItem> result = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_AVAILABLE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(fromRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca daftar barang tersedia.", e);
        }
    }

    @Override
    public void updateStatus(int itemId, ItemStatus status) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status.name().toLowerCase(Locale.ROOT));
            ps.setInt(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status barang ID " + itemId, e);
        }
    }

    private BookableItem fromRow(ResultSet rs) throws SQLException {
        int sellerId = rs.getInt("seller_id");
        User seller = users.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Penjual ID " + sellerId + " tidak ditemukan."));
        BigDecimal rawPrice = rs.getBigDecimal("price");
        long price = rawPrice == null ? 0L : rawPrice.longValue();
        ItemStatus status = ItemStatus.valueOf(rs.getString("status").toUpperCase(Locale.ROOT));
        return new BookableItem(
                rs.getInt("id"),
                seller,
                rs.getString("title"),
                price,
                status);
    }
}
