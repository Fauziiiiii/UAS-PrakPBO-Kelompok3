package prevo.auth;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import prevo.config.DBHelper;

public class PostgresUserRepository implements UserRepository {

    private static final String SQL_BASE_SELECT = """
            SELECT id, nim, email, name, password, jurusan, prodi, whatsapp,
                   role::text AS role, is_active, email_verified_at, whatsapp_verified_at
            FROM users
            """;

    private static final String SQL_FIND_BY_ID = SQL_BASE_SELECT + " WHERE id = ?";
    private static final String SQL_FIND_BY_EMAIL = SQL_BASE_SELECT + " WHERE LOWER(email) = LOWER(?)";
    private static final String SQL_FIND_ALL = SQL_BASE_SELECT + " ORDER BY id ASC";
    private static final String SQL_EXISTS = "SELECT 1 FROM users WHERE LOWER(nim) = LOWER(?) OR LOWER(email) = LOWER(?) LIMIT 1";
    private static final String SQL_INSERT = """
            INSERT INTO users (nim, email, name, password, jurusan, prodi, whatsapp, role, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?::user_role, ?)
            RETURNING id
            """;
    private static final String SQL_UPDATE_ACTIVE = "UPDATE users SET is_active = ? WHERE id = ?";
    private static final String SQL_MARK_VERIFIED = "UPDATE users SET email_verified_at = NOW(), whatsapp_verified_at = NOW() WHERE id = ?";

    @Override
    public Optional<User> findById(int id) {
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca pengguna berdasarkan ID.", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari pengguna berdasarkan email.", e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(fromRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar pengguna.", e);
        }
    }

    @Override
    public boolean existsByNimOrEmail(String nim, String email) {
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {
            ps.setString(1, nim == null ? "" : nim.trim());
            ps.setString(2, email == null ? "" : email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa duplikasi NIM/email.", e);
        }
    }

    @Override
    public int save(User user) {
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, user.getNim());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getName());
            ps.setString(4, user.getPasswordHash());
            if (user instanceof Mahasiswa m) {
                ps.setString(5, m.getJurusan());
                ps.setString(6, m.getProdi());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, user.getWhatsapp());
            ps.setString(8, user.getRole().name().toLowerCase(Locale.ROOT));
            ps.setBoolean(9, user.isActive());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new RuntimeException("Insert pengguna tidak mengembalikan ID.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pengguna ke PostgreSQL.", e);
        }
    }

    @Override
    public void updateActive(int userId, boolean active) {
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_ACTIVE)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status aktif pengguna.", e);
        }
    }

    @Override
    public void markVerified(int userId) {
        try (Connection conn = DBHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_MARK_VERIFIED)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status verifikasi pengguna.", e);
        }
    }

    private static User fromRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nim = rs.getString("nim");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password");
        String whatsapp = rs.getString("whatsapp");
        boolean active = rs.getBoolean("is_active");
        boolean emailVerified = rs.getTimestamp("email_verified_at") != null;
        boolean whatsappVerified = rs.getTimestamp("whatsapp_verified_at") != null;
        String role = rs.getString("role");

        if ("admin".equalsIgnoreCase(role)) {
            return new Admin(id, nim, name, email, passwordHash, whatsapp, active, emailVerified, whatsappVerified);
        }
        return new Mahasiswa(
                id,
                nim,
                name,
                email,
                passwordHash,
                whatsapp,
                active,
                emailVerified,
                whatsappVerified,
                rs.getString("jurusan"),
                rs.getString("prodi"));
    }
}
