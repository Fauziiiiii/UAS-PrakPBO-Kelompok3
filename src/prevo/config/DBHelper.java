package prevo.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Membuka koneksi PostgreSQL.
 *
 * <p>Nilai konfigurasi diambil berurutan:</p>
 * <ol>
 *   <li>environment variable proses: {@code DB_URL}, {@code DB_USER}, {@code DB_PASSWORD};</li>
 *   <li>file {@code .env} di root project (format {@code KEY=nilai} per baris);</li>
 *   <li>nilai bawaan di class ini.</li>
 * </ol>
 *
 * <p>Jadi tiap anggota cukup menyalin {@code .env.example} menjadi {@code .env} lalu
 * menyesuaikan URL, user, dan password database masing-masing. File {@code .env}
 * tidak di-commit.</p>
 */
public final class DBHelper {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/prevo_pbo";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "postgres";

    private static final Map<String, String> DOT_ENV = bacaDotEnv();

    private DBHelper() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                nilai("DB_URL", DEFAULT_URL),
                nilai("DB_USER", DEFAULT_USER),
                nilai("DB_PASSWORD", DEFAULT_PASSWORD));
    }

    /** Menampilkan sumber konfigurasi tanpa membocorkan password. */
    public static String ringkasanKonfigurasi() {
        return "url=" + nilai("DB_URL", DEFAULT_URL)
                + " user=" + nilai("DB_USER", DEFAULT_USER)
                + " password=" + (nilai("DB_PASSWORD", DEFAULT_PASSWORD).isEmpty() ? "(kosong)" : "(tersembunyi)");
    }

    private static String nilai(String key, String bawaan) {
        String dariEnv = System.getenv(key);
        if (dariEnv != null && !dariEnv.isBlank()) {
            return dariEnv.trim();
        }
        String dariFile = DOT_ENV.get(key);
        if (dariFile != null && !dariFile.isBlank()) {
            return dariFile;
        }
        return bawaan;
    }

    private static Map<String, String> bacaDotEnv() {
        Map<String, String> hasil = new HashMap<>();
        Path file = Path.of(".env");
        if (!Files.isReadable(file)) {
            return hasil;
        }
        try {
            for (String baris : Files.readAllLines(file)) {
                String s = baris.trim();
                if (s.isEmpty() || s.startsWith("#")) {
                    continue;
                }
                int pemisah = s.indexOf('=');
                if (pemisah <= 0) {
                    continue;
                }
                String kunci = s.substring(0, pemisah).trim();
                String nilai = s.substring(pemisah + 1).trim();
                // buang tanda kutip pembungkus bila ada
                if (nilai.length() >= 2
                        && ((nilai.startsWith("\"") && nilai.endsWith("\""))
                        || (nilai.startsWith("'") && nilai.endsWith("'")))) {
                    nilai = nilai.substring(1, nilai.length() - 1);
                }
                hasil.put(kunci, nilai);
            }
        } catch (IOException e) {
            System.err.println("Peringatan: gagal membaca .env (" + e.getMessage() + ")");
        }
        return hasil;
    }
}