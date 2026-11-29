package backend;

import java.sql.SQLException;
import java.util.List;

public class BMIController {
    private final RiwayatDAO riwayatDAO;

    public BMIController() {
        this.riwayatDAO = new RiwayatDAO();
    }

    public void validasiInput(String nama, String beratStr, String tinggiStr) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong!");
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
        }
        return new BMIAsiaPasifik(nama, beratBadan, tinggiBadan);
    }

    public List<KalkulatorBMI> hitungDuaStandar(String nama, double berat, double tinggi) {
        return List.of(
                buatKalkulator(nama, berat, tinggi, "Standar WHO Global"),
                buatKalkulator(nama, berat, tinggi, "Standar Asia-Pasifik")
        );
    }

    public void simpanRiwayat(List<KalkulatorBMI> hasil) throws SQLException {
        for (KalkulatorBMI kalkulator : hasil) {
            String standar = kalkulator instanceof BMIUmumWHO
                    ? "Standar WHO Global"
                    : "Standar Asia-Pasifik";
            RiwayatBMI riwayat = new RiwayatBMI(
                    kalkulator.getNama(),
                    kalkulator.getBeratBadan(),
                    kalkulator.getTinggiBadan(),
                    standar,
                    kalkulator.hitungBMI(),
                    kalkulator.getKategori(),
                    kalkulator.getBatasNormal(),
                    kalkulator.getSaranMakanan(),
                    kalkulator.getSaranOlahraga()
            );
            riwayatDAO.insert(riwayat);
        }
    }

    public List<RiwayatBMI> getSemuaRiwayat() throws SQLException {
        return riwayatDAO.getAll();
    }

    public boolean hapusRiwayat(int idRiwayat) throws SQLException {
        return riwayatDAO.deleteById(idRiwayat);
    }
}
