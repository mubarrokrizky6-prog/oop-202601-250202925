# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Melengkapi empat metode utama pada `JadwalPeminjaman`: `bentrok(Peminjaman)`, `semuaUrutMulai()`, `perAset()`, dan `hapus(String)`. Selain itu, menentukan keputusan desain pada batas waktu bentrok, mencatatnya di `docs/asumsi.md` (entri A-01), dan menuliskan pengujiannya di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/BatasBentrokTest.java`.

## Keputusan desain
- **Batas waktu bentrok (A-01):** Peminjaman `09:00-11:00` dan `11:00-13:00` pada aset yang sama diputuskan **tidak bentrok** (interval setengah terbuka `[mulai, selesai)`), dengan rumus `baru.getMulai().isBefore(ada.getSelesai()) && baru.getSelesai().isAfter(ada.getMulai())`. Dengan aturan ini, peminjaman dapat berlangsung berurutan tepat di jam pergantian.
- **Struktur data internal:** Mempertahankan satu `List<Peminjaman>` (`ArrayList`) sebagai *single source of truth* di dalam `JadwalPeminjaman` (selaras dengan `daftarMutable()` yang sudah tersedia). Pemilihan `List` saja menghindari risiko data tidak sinkron antara `List` dan `Map`/`Set` sekunder saat `tambah()` atau `hapus()` dipanggil. Pengelompokan pada `perAset()` dibentuk secara dinamis menggunakan `LinkedHashMap` dan pengurutan pada `semuaUrutMulai()` menggunakan salinan `ArrayList` dengan `Comparator.comparing(Peminjaman::getMulai)`.

## Kendala
Menentukan kondisi perbandingan `LocalDateTime` agar kasus tumpang tindih sebagian maupun terkandung penuh tetap terdeteksi bentrok, sementara kasus tepat bersentuhan di batas (`selesai == mulai`) tidak dianggap bentrok.

## Penggunaan AI
- Alat yang dipakai: Antigravity (AI Coding Assistant)
- Bagian yang dibantu AI: Implementasi `bentrok`, `semuaUrutMulai`, `perAset`, `hapus` di `JadwalPeminjaman`, dokumentasi `docs/asumsi.md` (A-01), serta pengisian `BatasBentrokTest`.
- Prompt utama:
  1. "Baca `docs/minggu-07.md` dan `Minggu07JadwalTest.java`. Bantu implementasikan `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus` di `JadwalPeminjaman` menggunakan koleksi Java dan `Comparator`."
  2. "Untuk aturan ambigu batas waktu bentrok (09:00-11:00 dan 11:00-13:00), saya putuskan tidak bentrok. Tolong sesuaikan kondisi di `bentrok()`, catat di `docs/asumsi.md`, dan tulis tesnya di `BatasBentrokTest.java`."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memilih mempertahankan satu `ArrayList` saja alih-alih menambah indeks `Map` terpisah agar kode lebih sederhana dan bebas dari masalah sinkronisasi saat penghapusan data.
- Satu hal yang saya pahami lebih baik sekarang: Cara memilih koleksi Java yang tepat (`List`, `Map`, `LinkedHashMap`) sesuai kebutuhan akses dan pengelompokan data, serta penggunaan `Comparator.comparing(...)` untuk mengurutkan objek secara bersih.
