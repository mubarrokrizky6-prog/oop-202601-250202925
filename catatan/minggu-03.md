# Catatan Minggu 03: Inheritance

## Yang saya kerjakan
Membuat hierarki class dan memakai ulang kode induk, field, konstruktor (dengan pemanggilan super), getter, serta mengimplementasikan getJenis() pada tiap subclass (Ruang, Laptop, AlatLab).

## Keputusan desain
- Meletakkan field dan validasi umum pada class induk (Aset), seperti kode dan nama aset.
- Menempatkan atribut khusus pada subclass masing-masing: kapasitas pada Ruang, spesifikasi dan nomor inventaris pada Laptop, serta laboratorium dan tingkat risiko pada AlatLab.
- Contoh inheritance kurang tepat dibanding komposisi: Penghitungan denda atau aturan peminjaman lebih tepat menggunakan komposisi (seperti Strategy Pattern) dibanding pewarisan hierarki class, karena mekanisme perhitungan denda dapat berubah atau bervariasi secara independen tanpa harus memodifikasi struktur hierarki jenis aset.

## Kendala
Menentukan pembagian field mana yang harus berada di class induk dan mana yang di subclass, serta memastikan validasi class induk tetap berjalan lewat super().

## Penggunaan AI
- Alat yang dipakai: Antigravity
- Bagian yang dibantu AI: Penyesuaian hierarki class Ruang, Laptop, dan AlatLab.
- Prompt utama: docs/minggu-03.md kerjakan
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memastikan class subclass adalah class konkret (bukan abstract) sehingga dapat diinstansiasi.
- Satu hal yang saya pahami lebih baik sekarang: Cara kerja pewarisan (inheritance), pemanggilan konstruktor induk dengan `super()`, dan kapan sebaiknya memakai komposisi alih-alih inheritance.

