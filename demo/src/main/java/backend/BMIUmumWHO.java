package backend;

/**
 * SUBCLASS 1 (Pilar OOP: Inheritance & Method Overriding).
 * Mengimplementasikan perhitungan klasifikasi BMI berdasarkan standar WHO Global
 * dengan rentang normal 18.5 - 24.9.
 */
public class BMIUmumWHO extends KalkulatorBMI {

    public BMIUmumWHO(String nama, double beratBadan, double tinggiBadan) {
        super(nama, beratBadan, tinggiBadan);
    }

    @Override
    public String getKategori() {
        double bmi = hitungBMI();
        if (bmi < 18.5) {
            return "Kurus (Underweight)";
        } else if (bmi < 25.0) {
            return "Normal";
        } else if (bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obesitas";
        }
    }

    @Override
    public String getBatasNormal() {
        return "18.5 - 24.9";
    }

    @Override
    public String getSaranMakanan() {
        String kategori = getKategori();
        switch (kategori) {
            case "Kurus (Underweight)":
                return "Tingkatkan asupan kalori sehat dengan protein tinggi (telur, dada ayam, ikan), karbohidrat kompleks, alpukat, dan kacang-kacangan. Makan 5-6 kali sehari dalam porsi terukur.";
            case "Normal":
                return "Pertahankan pola makan gizi seimbang: isi setengah piring dengan sayur dan buah, seperempat protein berkualitas, dan seperempat karbohidrat kompleks, serta cukupi kebutuhan air putih.";
            case "Overweight":
                return "Kurangi makanan tinggi gula, gorengan, dan karbohidrat olahan. Perbanyak serat dari sayuran hijau, protein tanpa lemak, serta terapkan defisit kalori ringan sekitar 300-500 kkal/hari.";
            default:
                return "Batasi ketat makanan berlemak jenuh, minuman manis, dan makanan cepat saji. Terapkan pola makan tinggi serat, rendah indeks glikemik, serta konsultasikan rencana diet dengan ahli gizi.";
        }
    }

    @Override
    public String getSaranOlahraga() {
        String kategori = getKategori();
        switch (kategori) {
            case "Kurus (Underweight)":
                return "Fokus pada latihan kekuatan (strength training) seperti angkat beban atau calisthenics 3x seminggu untuk membangun massa otot, disertai kardio ringan secukupnya.";
            case "Normal":
                return "Lakukan aktivitas aerobik intensitas sedang minimal 150 menit per minggu (jalan cepat, bersepeda, atau berenang) ditambah latihan kekuatan otot 2x seminggu.";
            case "Overweight":
                return "Lakukan latihan kardio rutin 30-45 menit sebanyak 4-5x seminggu (jalan cepat, bersepeda santai, renang) dan kombinasikan dengan latihan beban ringan.";
            default:
                return "Mulai dengan olahraga low-impact agar sendi tetap aman, seperti berjalan kaki 20-30 menit/hari, senam air, atau sepeda statis secara bertahap dan konsisten.";
        }
    }
}
