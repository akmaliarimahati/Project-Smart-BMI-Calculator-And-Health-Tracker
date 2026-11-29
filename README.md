# SmartBMI Calculator and Health Tracker

Aplikasi desktop untuk menghitung Indeks Massa Tubuh (BMI) yaitu ukuran perbandingan berat badan (dalam kilogram) terhadap kuadrat tinggi badan (dalam meter) untuk menilai kategori berat badan seseorang dengan pilihan standar WHO atau Asia-Pasifik, lengkap dengan rekomendasi makanan dan olahraga serta riwayat perhitungan. Dibuat sebagai Tugas Project Akhir mata kuliah Pemrograman Berorientasi Objek (PBO).

## Anggota Kelompok

| [Abdurahman Syafiq] | [254107060100] |
| [Akmalia Rima Hati] | [254107060039] | 
| [Aulia Zahwa] | [254107060066] | 
| [Evan Fernanda] | [254107060128] | 
| [Rachmah Nur Chotimah] | [254107060052] |

## Fitur Utama

- Input data pengguna (nama, usia, jenis kelamin, berat, tinggi)
- Pilihan standar klasifikasi: WHO atau Asia-Pasifik
- Validasi input (kolom kosong, angka tidak valid, nilai di luar batas)
- Rekomendasi makanan dan olahraga sesuai kategori BMI
- Tabel riwayat perhitungan

## Struktur Folder
── backend/
│   ├── RekomendasiKesehatan.java   (Interface)
│   ├── KalkulatorBMI.java          (Abstract Class)
│   ├── BMIUmumWHO.java             (Subclass 1)
│   ├── BMIAsiaPasifik.java         (Subclass 2)
│   ├── RiwayatBMI.java             (Entity Model)
│   └── BMIController.java          (Controller / Data Storage ArrayList)
└── frontend/
    └── MainBMIFrame.java           (Main GUI JFrame)

## Penerapan Konsep OOP

### Abstract Class


### Interface



### Inheritance dan Polymorphism
