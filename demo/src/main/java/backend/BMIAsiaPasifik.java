package backend;

/**
 * SUBCLASS 2 (Pilar OOP: Inheritance & Method Overriding).
 * Mengimplementasikan perhitungan klasifikasi BMI berdasarkan standar Asia-Pasifik
 * dengan rentang normal lebih ketat yaitu 18.5 - 22.9.
 */
public class BMIAsiaPasifik extends KalkulatorBMI {

    public BMIAsiaPasifik(String nama, double beratBadan, double tinggiBadan) {
        super(nama, beratBadan, tinggiBadan);
    }

    @Override
    public String getKategori() {
        double bmi = hitungBMI();
        if (bmi < 18.5) {
            return "Kurus (Underweight)";
        } else if (bmi < 23.0) {
            return "Normal";
        } else if (bmi < 25.0) {
            return "Overweight / Berisiko";
        } else {
            return "Obesitas";
        }
    }

    @Override
    public String getBatasNormal() {
        return "18.5 - 22.9";
    }

    @Override
    public String getSaranMakanan() {
        String kategori = getKategori();
        switch (kategori) {
            case "Kurus (Underweight)":
                return "Tambahkan asupan protein nabati dan hewani (tempe, tahu, ikan, telur) serta lemak sehat. Konsumsi camilan bergizi seperti susu, pisang, atau roti gandum di sela jam makan.";
            case "Normal":
                return "Jaga kestabilan berat badan dengan membatasi konsumsi garam, gula tambahan, dan nasi putih berlebih. Pilih sumber karbohidrat berserat seperti beras merah atau oat.";
            case "Overweight / Berisiko":
                return "Waspadai risiko sindrom metabolik. Kurangi porsi karbohidrat sederhana, hindari minuman berpemanis, perbanyak sayuran berserat tinggi, dan pilih lauk yang dikukus atau dipanggang.";
            default:
                return "Terapkan defisit kalori terstruktur dengan mengutamakan sayuran rendah kalori, protein rendah lemak, serta hentikan konsumsi makanan olahan dan camilan tinggi natrium.";
        }
    }

    @Override
    public String getSaranOlahraga() {
        String kategori = getKategori();
        switch (kategori) {
            case "Kurus (Underweight)":
                return "Lakukan latihan ketahanan otot 3x seminggu (push-up, squat, latihan beban ringan) dan hindari latihan kardio berdurasi panjang secara berlebihan.";
            case "Normal":
                return "Pertahankan kebugaran dengan olahraga aerobik 150 menit/minggu (jogging ringan, bulu tangkis, atau berenang) serta peregangan rutin setiap hari.";
            case "Overweight / Berisiko":
                return "Tingkatkan aktivitas kardio harian 30-45 menit (jalan cepat, jogging ringan, atau senam aerobik) minimal 5x seminggu untuk menurunkan risiko lemak viseral.";
            default:
                return "Prioritaskan aktivitas fisik aman sendi seperti jalan santai 30 menit setiap hari, bersepeda statis, atau berenang, lalu tingkatkan durasi secara bertahap.";
        }
    }
}
