package Prevo.frontend;

import Prevo.config.DBHelper;
import java.sql.Connection;
import java.sql.SQLException;

public class TestKoneksi {

    public static void main(String[] args) {
        try (Connection con = DBHelper.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
