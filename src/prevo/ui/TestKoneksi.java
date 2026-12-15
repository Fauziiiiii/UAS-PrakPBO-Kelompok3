package prevo.ui;

import java.sql.Connection;
import java.sql.SQLException;
import prevo.config.DBHelper;

public class TestKoneksi {

    public static void main(String[] args) {
        System.out.println("Konfigurasi: " + DBHelper.ringkasanKonfigurasi());
        try (Connection con = DBHelper.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
