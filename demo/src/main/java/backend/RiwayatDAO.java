package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk operasi CRUD tabel riwayat_bmi di PostgreSQL.
 */
public class RiwayatDAO {
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public void insert(RiwayatBMI r) throws SQLException {
        String sql = "INSERT INTO riwayat_bmi "
                + "(nama, berat_badan, tinggi_badan, skor_bmi, standar_bmi, kategori, "
                + "batas_normal, saran_makanan, saran_olahraga) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getNama());
            ps.setDouble(2, r.getBeratBadan());
            ps.setDouble(3, r.getTinggiBadan());
            ps.setDouble(4, r.getSkorBMI());
            ps.setString(5, r.getStandar());
            ps.setString(6, r.getKategori());
            ps.setString(7, r.getBatasNormal());
            ps.setString(8, r.getSaranMakanan());
            ps.setString(9, r.getSaranOlahraga());
            ps.executeUpdate();
        }
    }

    public List<RiwayatBMI> getAll() throws SQLException {
        List<RiwayatBMI> daftar = new ArrayList<>();
        String sql = "SELECT id_riwayat, nama, berat_badan, tinggi_badan, skor_bmi, standar_bmi, "
                + "kategori, batas_normal, saran_makanan, saran_olahraga, tanggal_perhitungan "
                + "FROM riwayat_bmi ORDER BY id_riwayat DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("tanggal_perhitungan");
                String waktu = (ts != null) ? ts.toLocalDateTime().format(FORMAT_WAKTU) : "-";

                RiwayatBMI r = new RiwayatBMI(
                        rs.getInt("id_riwayat"),
                        rs.getString("nama"),
                        rs.getDouble("berat_badan"),
                        rs.getDouble("tinggi_badan"),
                        rs.getString("standar_bmi"),
                        rs.getDouble("skor_bmi"),
                        rs.getString("kategori"),
                        rs.getString("batas_normal"),
                        rs.getString("saran_makanan"),
                        rs.getString("saran_olahraga"),
                        waktu
                );
                daftar.add(r);
            }
        }
        return daftar;
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM riwayat_bmi WHERE id_riwayat = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
