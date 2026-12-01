package backend;

/**
 * ENTITY MODEL (Pilar OOP: Encapsulation).
 * Merepresentasikan satu entri data riwayat perhitungan BMI pengguna di database.
 */
public class RiwayatBMI {
    private final int idRiwayat;
    private final String nama;
    private final double beratBadan;
    private final double tinggiBadan;
    private final String standar;
    private final double skorBMI;
    private final String kategori;
    private final String batasNormal;
    private final String saranMakanan;
    private final String saranOlahraga;
    private final String waktu;

    // Constructor A: untuk data baru sebelum disimpan ke database (belum memiliki id & waktu)
    public RiwayatBMI(String nama, double beratBadan, double tinggiBadan,
                      String standar, double skorBMI, String kategori,
                      String batasNormal, String saranMakanan, String saranOlahraga) {
        this.idRiwayat = 0;
        this.nama = nama;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
        this.standar = standar;
        this.skorBMI = skorBMI;
        this.kategori = kategori;
        this.batasNormal = batasNormal;
        this.saranMakanan = saranMakanan;
        this.saranOlahraga = saranOlahraga;
        this.waktu = "";
    }

    // Constructor B: lengkap untuk data hasil SELECT dari database PostgreSQL
    public RiwayatBMI(int idRiwayat, String nama, double beratBadan, double tinggiBadan,
                      String standar, double skorBMI, String kategori,
                      String batasNormal, String saranMakanan, String saranOlahraga, String waktu) {
        this.idRiwayat = idRiwayat;
        this.nama = nama;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
        this.standar = standar;
        this.skorBMI = skorBMI;
        this.kategori = kategori;
        this.batasNormal = batasNormal;
        this.saranMakanan = saranMakanan;
        this.saranOlahraga = saranOlahraga;
        this.waktu = waktu;
    }

    public int getIdRiwayat() {
        return idRiwayat;
    }

    public String getNama() {
        return nama;
    }

    public double getBeratBadan() {
        return beratBadan;
    }

    public double getTinggiBadan() {
        return tinggiBadan;
    }

    public String getStandar() {
        return standar;
    }

    public double getSkorBMI() {
        return skorBMI;
    }

    public String getKategori() {
        return kategori;
    }

    public String getBatasNormal() {
        return batasNormal;
    }

    public String getSaranMakanan() {
        return saranMakanan;
    }

    public String getSaranOlahraga() {
        return saranOlahraga;
    }

    public String getWaktu() {
        return waktu;
    }
}
