package backend;

/**
 * ABSTRACT CLASS (Pilar OOP: Abstraction & Encapsulation).
 * Menjadi kerangka dasar perhitungan BMI dan mengimplementasikan
 * interface RekomendasiKesehatan. Method konkret hitungBMI() diwariskan
 * ke seluruh subclass, sedangkan penentuan kategori & batas normal
 * didelegasikan melalui method abstract.
 */
public abstract class KalkulatorBMI implements RekomendasiKesehatan {
    protected String nama;
    protected double beratBadan;   // dalam satuan kilogram (kg)
    protected double tinggiBadan;  // disimpan dalam satuan sentimeter (cm)

    public KalkulatorBMI(String nama, double beratBadan, double tinggiBadan) {
        this.nama = nama;
        this.beratBadan = beratBadan;
        this.tinggiBadan = tinggiBadan;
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

    /**
     * Method konkret untuk menghitung skor BMI.
     * Mengonversi tinggi badan dari cm ke meter sebelum dihitung.
     */
    public double hitungBMI() {
        double tinggiMeter = tinggiBadan / 100.0;
        return beratBadan / (tinggiMeter * tinggiMeter);
    }

    // Method abstract yang wajib di-override oleh setiap subclass standar BMI
    public abstract String getKategori();
    public abstract String getBatasNormal();
}
