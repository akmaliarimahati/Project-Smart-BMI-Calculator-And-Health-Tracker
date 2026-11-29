package backend;

public class RiwayatBMI {
    private int idRiwayat;
    private String nama;
    private double beratBadan;
    private double tinggiBadan;
    private String standar;
    private double skorBMI;
    private String kategori;
    private String batasNormal;
    private String saranMakanan;
    private String saranOlahraga;
    private String waktu;

    public RiwayatBMI(String nama, double beratBadan, double tinggiBadan, String standar,
                      double skorBMI, String kategori, String batasNormal,
                      String saranMakanan, String saranOlahraga) {
        this.nama = nama;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
        this.standar = standar;
        this.skorBMI = skorBMI;
        this.kategori = kategori;
        this.batasNormal = batasNormal;
        this.saranMakanan = saranMakanan;
        this.saranOlahraga = saranOlahraga;
    }

    public RiwayatBMI(int idRiwayat, String nama, double beratBadan, double tinggiBadan,
                      String standar, double skorBMI, String kategori, String batasNormal,
                      String saranMakanan, String saranOlahraga, String waktu) {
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
