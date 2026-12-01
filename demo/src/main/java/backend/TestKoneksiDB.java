package backend;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Pengujian sederhana koneksi ke database PostgreSQL db_smartbmi.
 */
public class TestKoneksiDB {
    public static void main(String[] args) {
        try (Connection conn = KoneksiDB.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database db_smartbmi BERHASIL!");
            }
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke database db_smartbmi: " + e.getMessage());
        }
    }
}
