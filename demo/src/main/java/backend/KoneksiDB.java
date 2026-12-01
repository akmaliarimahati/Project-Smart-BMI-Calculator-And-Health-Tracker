package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Mengelola koneksi JDBC ke database PostgreSQL db_smartbmi.
 */
public class KoneksiDB {
    private static final String URL = "jdbc:postgresql://localhost:5432/db_smartbmi";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver JDBC PostgreSQL tidak ditemukan. Pastikan dependency org.postgresql:postgresql ada di pom.xml.",
                    e
            );
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
