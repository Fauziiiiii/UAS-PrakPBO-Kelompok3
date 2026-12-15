package prevo.transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.config.DBHelper;
import prevo.core.PrevoException;
import prevo.core.enums.TransactionStatus;

public class PostgresTransactionRepository implements TransactionRepository {

    private static final String SQL_BASE_SELECT = """
            SELECT id, item_id, buyer_id, seller_id, status::text AS status,
                   agreed_price, meetup_location, meetup_time, seller_confirmed_at, expires_at
            FROM transactions
            """;

    private static final String SQL_FIND_BY_ID = SQL_BASE_SELECT + " WHERE id = ?";
    private static final String SQL_FIND_BY_BUYER = SQL_BASE_SELECT + " WHERE buyer_id = ? ORDER BY id DESC";
    private static final String SQL_FIND_BY_SELLER = SQL_BASE_SELECT + " WHERE seller_id = ? ORDER BY id DESC";
    private static final String SQL_LATEST_BOOKING_ID = """
            SELECT id FROM transactions
            WHERE item_id = ? AND buyer_id = ? AND status = 'pending'::transaction_status
            ORDER BY id DESC LIMIT 1
            """;

    private static final String CALL_CREATE_BOOKING = "CALL create_booking(?, ?)";
    private static final String CALL_UPDATE_DEAL = "CALL update_booking_deal(?, ?, ?, ?, ?)";
    private static final String CALL_DISABLE_EXPIRY = "CALL disable_transaction_expiry(?, ?)";
    private static final String CALL_CONFIRM_HANDOVER = "CALL confirm_seller_handover(?, ?)";
    private static final String CALL_COMPLETE = "CALL complete_transaction(?, ?)";
    private static final String CALL_CANCEL = "CALL cancel_transaction(?, ?, ?)";

    private final BookableItemRepository items;
    private final UserRepository users;

    public PostgresTransactionRepository(BookableItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    @Override
    public Optional<Transaction> findById(int id) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrapSqlException("Gagal membaca transaksi berdasarkan ID.", e);
        }
    }

    @Override
    public List<Transaction> findByBuyer(int buyerId) {
        return queryList(SQL_FIND_BY_BUYER, buyerId);
    }

    @Override
    public List<Transaction> findBySeller(int sellerId) {
        return queryList(SQL_FIND_BY_SELLER, sellerId);
    }

    @Override
    public int createBooking(int itemId, int buyerId) {
        try (Connection conn = DBHelper.getConnection()) {
            try (PreparedStatement call = conn.prepareStatement(CALL_CREATE_BOOKING)) {
                call.setInt(1, itemId);
                call.setInt(2, buyerId);
                call.execute();
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_LATEST_BOOKING_ID)) {
                ps.setInt(1, itemId);
                ps.setInt(2, buyerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                    throw new RuntimeException("Booking dibuat tetapi ID transaksi tidak ditemukan.");
                }
            }
        } catch (SQLException e) {
            throw wrapSqlException("Gagal membuat booking transaksi.", e);
        }
    }

    @Override
    public void saveDeal(int txId, int sellerId, long agreedPrice, String location, Instant meetupTime) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(CALL_UPDATE_DEAL)) {
            ps.setInt(1, txId);
            ps.setInt(2, sellerId);
            ps.setBigDecimal(3, BigDecimal.valueOf(agreedPrice));
            if (location == null || location.isBlank()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, location);
            }
            if (meetupTime == null) {
                ps.setNull(5, Types.TIMESTAMP_WITH_TIMEZONE);
            } else {
                ps.setTimestamp(5, Timestamp.from(meetupTime));
            }
            ps.execute();
        } catch (SQLException e) {
            throw wrapSqlException("Gagal memperbarui kesepakatan transaksi.", e);
        }
    }

    @Override
    public void disableExpiry(int txId, int sellerId) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(CALL_DISABLE_EXPIRY)) {
            ps.setInt(1, txId);
            ps.setInt(2, sellerId);
            ps.execute();
        } catch (SQLException e) {
            throw wrapSqlException("Gagal menonaktifkan batas waktu transaksi.", e);
        }
    }

    @Override
    public void confirmHandover(int txId, int sellerId) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(CALL_CONFIRM_HANDOVER)) {
            ps.setInt(1, txId);
            ps.setInt(2, sellerId);
            ps.execute();
        } catch (SQLException e) {
            throw wrapSqlException("Gagal mengonfirmasi serah terima penjual.", e);
        }
    }

    @Override
    public void complete(int txId, int actorId) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(CALL_COMPLETE)) {
            ps.setInt(1, txId);
            ps.setInt(2, actorId);
            ps.execute();
        } catch (SQLException e) {
            throw wrapSqlException("Gagal menyelesaikan transaksi.", e);
        }
    }

    @Override
    public void cancel(int txId, int actorId, String reason) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(CALL_CANCEL)) {
            ps.setInt(1, txId);
            ps.setInt(2, actorId);
            if (reason == null || reason.isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, reason);
            }
            ps.execute();
        } catch (SQLException e) {
            throw wrapSqlException("Gagal membatalkan transaksi.", e);
        }
    }

    private List<Transaction> queryList(String sql, int userId) {
        List<Transaction> result = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(fromRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw wrapSqlException("Gagal membaca daftar transaksi.", e);
        }
    }

    private Transaction fromRow(ResultSet rs) throws SQLException {
        int itemId = rs.getInt("item_id");
        int buyerId = rs.getInt("buyer_id");
        int sellerId = rs.getInt("seller_id");

        BookableItem item = items.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Barang ID " + itemId + " tidak ditemukan."));
        User buyer = users.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Pembeli ID " + buyerId + " tidak ditemukan."));
        User seller = users.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Penjual ID " + sellerId + " tidak ditemukan."));

        TransactionStatus status = TransactionStatus.valueOf(rs.getString("status").toUpperCase(Locale.ROOT));
        BigDecimal rawPrice = rs.getBigDecimal("agreed_price");
        long agreedPrice = rawPrice == null ? 0L : rawPrice.longValue();

        return new Transaction(
                rs.getInt("id"),
                item,
                buyer,
                seller,
                status,
                agreedPrice,
                rs.getString("meetup_location"),
                toInstant(rs.getTimestamp("meetup_time")),
                toInstant(rs.getTimestamp("seller_confirmed_at")),
                toInstant(rs.getTimestamp("expires_at")));
    }

    private static Instant toInstant(Timestamp ts) {
        return ts == null ? null : ts.toInstant();
    }

    // P0001 adalah RAISE EXCEPTION dari stored procedure PostgreSQL.
    private static RuntimeException wrapSqlException(String context, SQLException e) {
        if ("P0001".equals(e.getSQLState())) {
            return new PrevoException(e.getMessage(), e);
        }
        return new RuntimeException(context, e);
    }
}
