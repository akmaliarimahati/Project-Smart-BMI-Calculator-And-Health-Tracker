package backend;

/**
 * INTERFACE (Pilar OOP: Abstraction / Kontrak Perilaku).
 * Mendefinisikan kontrak method rekomendasi kesehatan yang wajib
 * diimplementasikan oleh kelas kalkulator BMI.
 */
public interface RekomendasiKesehatan {
    String getSaranMakanan();
    String getSaranOlahraga();
}
