# Catatan Minggu 04: Polymorphism

## Yang saya kerjakan
Mengimplementasikan dynamic binding dan method overriding pada method `hitungDenda(int hariTerlambat)` di class `Aset` dan subclass-nya (`Ruang`, `Laptop`, `AlatLab`) sesuai multiplier masing-masing jenis aset dan tarif dari `Varian`. Selain itu, mengimplementasikan method overloading `cari(String kata)` dan `cari(String kata, JenisAset jenis)` pada class `KatalogAset`.

## Keputusan desain
- Menggunakan overriding untuk `hitungDenda` di setiap subclass agar kalkulasi denda disesuaikan dengan multiplier masing-masing (Ruang 1x, Laptop 2x, AlatLab 4x) yang dikalikan dengan tarif dasar varian aktif (`Varian.aktif().dendaPerHari`).
- Melakukan validasi input `hariTerlambat < 0` dengan melempar `IllegalArgumentException`.
- Menggunakan overloading pada method `cari` di mana `cari(kata, jenis)` memanfaatkan hasil dari pemanggilan `cari(kata)` lalu memfilter berdasarkan jenis aset (`JenisAset`), sehingga menghindari duplikasi kode pencocokan string nama.

## Kendala
Memastikan penanganan perbandingan string nama bersifat case-insensitive dan mengoreksi deklarasi class concrete (`Ruang` dan `AlatLab`) agar tidak abstract sehingga dapat diinstansiasi dengan benar.

## Penggunaan AI
- Alat yang dipakai: Antigravity
- Bagian yang dibantu AI: Implementasi overriding `hitungDenda` pada `Aset`, `Ruang`, `Laptop`, `AlatLab` serta overloading `cari` pada `KatalogAset`.
- Prompt utama: 
Saya sedang mengerjakan tugas praktikum Java OOP Minggu 04 tentang Polymorphism tolong bantu saya menemukan dan membuat superclass Aset,membuat subclass Ruang, Laptop, dan AlatLab,menerapkan dynamic binding dan method overriding pada hitungDenda(int hariTerlambat) tolong semua kerjakan bantu saya
Berikan kode lengkap, struktur folder, serta penjelasan sederhana seperti mahasiswa semester 2. Jangan menggunakan implementasi yang terlalu rumit.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Menjaga konsistensi struktur kode dan memastikan class `Ruang` dan `AlatLab` tidak abstract agar dapat diinstansiasi.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan mendasar antara method overriding (polimorfisme dinamis dengan perilaku berbeda di subclass) dan method overloading (polimorfisme statis dengan nama method sama tetapi tanda tangan parameter berbeda).
