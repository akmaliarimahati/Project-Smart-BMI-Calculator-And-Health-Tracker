
package backend;

import java.sql.Connection;

public class TestKoneksiDB {

    public static void main(String[] args) {

        System.out.println("Mengecek koneksi database...");

        Connection conn = KoneksiDB.getConnection();

        if (conn != null) {
            System.out.println("================================");
            System.out.println("KONEKSI DATABASE BERHASIL!");
            System.out.println("Database: smartbmi_db");
            System.out.println("================================");

            try {
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            System.out.println("KONEKSI DATABASE GAGAL!");
        }
    }
}
