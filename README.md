# SmartBMI Calculator and Health Tracker

Aplikasi desktop Java Swing untuk menghitung Indeks Massa Tubuh (BMI) menggunakan standar WHO Global dan Asia-Pasifik sekaligus. Aplikasi menyediakan kategori, batas normal, rekomendasi makanan dan olahraga, serta menyimpan riwayat dua standar ke PostgreSQL.

## Anggota Kelompok

| Nama | NIM |
|---|---|
| Abdurahman Syafiq | 254107060100 |
| Akmalia Rima Hati | 254107060039 |
| Aulia Zahwa | 254107060066 |
| Evan Fernanda | 254107060128 |
| Rachmah Nur Chotimah | 254107060052 |

## Fitur Utama

- Input nama, berat badan, dan tinggi badan.
- Validasi kolom kosong, format angka, dan nilai yang tidak positif.
- Perhitungan dua standar sekaligus: WHO Global dan Asia-Pasifik.
- Tampilkan skor BMI, kategori berwarna, batas normal, serta rekomendasi makanan dan olahraga.
- Penyimpanan dan pembacaan riwayat melalui PostgreSQL.
- Muat ulang dan hapus riwayat terpilih berdasarkan `id_riwayat`.
- Dialog error PostgreSQL yang jelas apabila database tidak tersedia.

## Struktur Folder

```text
demo/
├── pom.xml
└── src/main/java/
    ├── backend/
    │   ├── RekomendasiKesehatan.java
    │   ├── KalkulatorBMI.java
    │   ├── BMIUmumWHO.java
    │   ├── BMIAsiaPasifik.java
    │   ├── RiwayatBMI.java
    │   ├── BMIController.java
    │   ├── RiwayatDAO.java
    │   ├── KoneksiDB.java
    │   └── TestKoneksiDB.java
    └── frontend/
        ├── KategoriPillRenderer.java
        ├── MainBMIFrame.java
        ├── RangeBarPanel.java
        └── RoundedPanel.java
```

## Penerapan Konsep OOP

### Abstract Class

`KalkulatorBMI` adalah abstract class yang menyimpan `nama`, `beratBadan`, dan `tinggiBadan`. Method konkret `hitungBMI()` menghitung skor, sedangkan `getKategori()` dan `getBatasNormal()` bersifat abstract.

### Interface

`RekomendasiKesehatan` mendefinisikan kontrak `getSaranMakanan()` dan `getSaranOlahraga()`. Kedua method diimplementasikan oleh `BMIUmumWHO` dan `BMIAsiaPasifik`.

### Inheritance dan Polymorphism

`BMIUmumWHO` dan `BMIAsiaPasifik` mewarisi `KalkulatorBMI` dan override `getKategori()`, `getBatasNormal()`, `getSaranMakanan()`, serta `getSaranOlahraga()`.

`BMIController.hitungDuaStandar()` membuat `List<KalkulatorBMI>` yang berisi objek `BMIUmumWHO` dan `BMIAsiaPasifik`. Pemanggilan method melalui referensi induk `KalkulatorBMI` merupakan polymorphism dan menghasilkan klasifikasi serta rekomendasi sesuai subclassnya.

## Database

Gunakan database PostgreSQL bernama `db_smartbmi`. Konfigurasi koneksi berada di `KoneksiDB.java` dengan user dan password `postgres`.

```sql
create table riwayat_bmi (
    id_riwayat serial primary key,
    nama varchar(100) not null,
    berat_badan double precision not null,
    tinggi_badan double precision not null,
    skor_bmi double precision not null,
    standar_bmi varchar(30) not null,
    kategori varchar(50) not null,
    batas_normal varchar(30),
    saran_makanan text,
    saran_olahraga text,
    tanggal_perhitungan timestamp default current_timestamp
);
```

## Alur Program

1. Pengguna memasukkan nama, berat badan, dan tinggi badan.
2. `BMIController.validasiInput()` memvalidasi input.
3. `BMIController.hitungDuaStandar()` membuat satu objek WHO dan satu objek Asia-Pasifik melalui polymorphism.
4. `MainBMIFrame` menampilkan dua panel hasil secara terpisah.
5. `BMIController.simpanRiwayat()` mengubah setiap hasil menjadi `RiwayatBMI` dan menyimpan dua baris melalui `RiwayatDAO.insert()`.
6. `RiwayatDAO.getAll()` memuat riwayat saat aplikasi dibuka, setelah hitung, dan saat tombol "Muat Ulang" ditekan.
7. Hapus Terpilih membaca `id_riwayat` dari list paralel dan memanggil `RiwayatDAO.deleteById()`.

## Cara Menjalankan

Jalankan dari folder `demo`:

```bash
mvn compile exec:java -Dexec.mainClass=frontend.MainBMIFrame
```

Untuk pengujian koneksi database:

```bash
mvn compile exec:java -Dexec.mainClass=backend.TestKoneksiDB
```

Pastikan PostgreSQL berjalan dan tabel `riwayat_bmi` sudah tersedia pada database `db_smartbmi`.

## Screenshots

Tambahkan tangkapan layar aplikasi pada bagian ini.
