package backend;

import java.sql.SQLException;
import java.util.List;

/**
 * CONTROLLER.
 * Menangani validasi input, pembuatan objek kalkulator BMI (Polymorphism),
 * serta pengelolaan riwayat ke database PostgreSQL melalui RiwayatDAO.
 */
public class BMIController {
    private final RiwayatDAO riwayatDAO;

    public BMIController() {
        this.riwayatDAO = new RiwayatDAO();
    }

    public void validasiInput(String nama, String beratStr, String tinggiStr) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong!");
        }
        if (beratStr == null || beratStr.trim().isEmpty()
                || tinggiStr == null || tinggiStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Berat badan dan tinggi badan tidak boleh kosong!");
        }

        double berat = Double.parseDouble(beratStr.trim());
        double tinggi = Double.parseDouble(tinggiStr.trim());

        if (berat <= 0 || tinggi <= 0) {
            throw new IllegalArgumentException("Berat badan dan tinggi badan harus lebih besar dari 0!");
        }
    }

    public KalkulatorBMI buatKalkulator(String nama, double beratBadan, double tinggiBadan, String standar) {
        if ("Standar WHO Global".equals(standar)) {
            return new BMIUmumWHO(nama, beratBadan, tinggiBadan);
        } else {
            return new BMIAsiaPasifik(nama, beratBadan, tinggiBadan);
        }
    }

    public RiwayatBMI simpanHasil(KalkulatorBMI kalkulator, String standar) throws SQLException {
        double skorBMI = kalkulator.hitungBMI();
        String kategori = kalkulator.getKategori();
        String batasNormal = kalkulator.getBatasNormal();
        String saranMakanan = kalkulator.getSaranMakanan();
        String saranOlahraga = kalkulator.getSaranOlahraga();

        RiwayatBMI riwayat = new RiwayatBMI(
                kalkulator.getNama(),
                kalkulator.getBeratBadan(),
                kalkulator.getTinggiBadan(),
                standar,
                skorBMI,
                kategori,
                batasNormal,
                saranMakanan,
                saranOlahraga
        );
        riwayatDAO.insert(riwayat);
        return riwayat;
    }

    public List<RiwayatBMI> getSemuaRiwayat() throws SQLException {
        return riwayatDAO.getAll();
    }

    public boolean hapusRiwayat(int idRiwayat) throws SQLException {
        return riwayatDAO.deleteById(idRiwayat);
    }
}
