package backend;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * CONTROLLER.
 * Mengelola validasi input, pembuatan objek kalkulator BMI,
 * serta operasi CRUD dasar pada ArrayList<RiwayatBMI>.
 */
public class BMIController {
    private final ArrayList<RiwayatBMI> daftarRiwayat;
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public BMIController() {
        this.daftarRiwayat = new ArrayList<>();
    }

    /**
     * Memvalidasi teks input pengguna.
     * Melempar NumberFormatException jika format angka tidak valid,
     * atau IllegalArgumentException jika kosong / bernilai <= 0.
     */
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

    /**
     * Factory method di controller untuk membuat instance KalkulatorBMI (Polymorphism).
     */
    public KalkulatorBMI buatKalkulator(String nama, double beratBadan, double tinggiBadan, String standar) {
        if ("Standar WHO Global".equals(standar)) {
            return new BMIUmumWHO(nama, beratBadan, tinggiBadan);
        } else {
            return new BMIAsiaPasifik(nama, beratBadan, tinggiBadan);
        }
    }

    /**
     * Create: menghitung hasil dari objek kalkulator dan menyimpannya ke ArrayList.
     */
    public RiwayatBMI tambahRiwayat(KalkulatorBMI kalkulator, String standar) {
        double skorBMI = kalkulator.hitungBMI();
        String kategori = kalkulator.getKategori();
        String waktu = LocalDateTime.now().format(FORMAT_WAKTU);

        RiwayatBMI riwayat = new RiwayatBMI(
                kalkulator.getNama(),
                kalkulator.getBeratBadan(),
                kalkulator.getTinggiBadan(),
                standar,
                skorBMI,
                kategori,
                waktu
        );
        daftarRiwayat.add(riwayat);
        return riwayat;
    }

    /**
     * Delete: menghapus data riwayat berdasarkan index baris.
     */
    public boolean hapusRiwayat(int index) {
        if (index >= 0 && index < daftarRiwayat.size()) {
            daftarRiwayat.remove(index);
            return true;
        }
        return false;
    }

    /**
     * Read: mengembalikan salinan daftar seluruh riwayat BMI.
     */
    public ArrayList<RiwayatBMI> getSemuaRiwayat() {
        return new ArrayList<>(daftarRiwayat);
    }
}
