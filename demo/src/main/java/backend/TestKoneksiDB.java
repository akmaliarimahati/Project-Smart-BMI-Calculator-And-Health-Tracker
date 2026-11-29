package backend;

import java.sql.Connection;
import java.sql.SQLException;

public class TestKoneksiDB {

    public static void main(String[] args) {

        System.out.println("Mengecek koneksi database...");

        try (Connection conn = KoneksiDB.getConnection()) {
            System.out.println("================================");
            System.out.println("KONEKSI DATABASE BERHASIL!");
            System.out.println("Database: db_smartbmi");
            System.out.println("================================");
        } catch (SQLException ex) {
            System.out.println("KONEKSI DATABASE GAGAL!");
            System.out.println("Error: " + ex.getMessage());
        }
    }
}
