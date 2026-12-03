# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Mengubah konstruktor tiga exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`) agar menyertakan konteks yang jelas (kode aset, id peminjam & kuota, serta status asal & tujuan), mengimplementasikan validasi perpindahan status pada `Peminjaman.ubahStatus`, dan melengkapi `JadwalPeminjaman` (`bentrok`, `semuaUrutMulai`, `perAset`, `hapus`, dan `ajukan`) beserta tes keputusan desain di folder `mahasiswa/`.

## Keputusan desain
- Menggunakan `Map<StatusPeminjaman, Set<StatusPeminjaman>>` (berbasis `EnumSet`) pada `Peminjaman.ubahStatus` untuk mendefinisikan transisi status yang sah sesuai `docs/aturan-bisnis.md`. Pengecekan dilakukan sebelum field `status` diubah sehingga state objek tetap konsisten jika melempar `StatusTidakSahException`.
- Sesuai `docs/asumsi.md` (A-07): peminjaman berstatus `DIAJUKAN` tidak dihitung ke dalam kuota laptop (hanya `DISETUJUI` dan `DIPINJAM`), serta peminjaman berstatus `DITOLAK` dan `DIBATALKAN` diabaikan saat pengecekan `bentrok` karena tidak jadi menempati jadwal.
- Pada `JadwalPeminjaman.ajukan`, validasi bentrok dan kuota laptop dijalankan sebelum `daftar.add(baru)` sehingga jadwal tidak berubah ketika exception dilempar.

## Kendala
Menyelaraskan kembali metode `JadwalPeminjaman` dari Minggu 7 (`bentrok`, `semuaUrutMulai`, `perAset`, `hapus`) agar integrasi dengan `ajukan` dan seluruh tes berjalan tanpa error kompilasi, sekaligus memastikan pesan exception memuat informasi yang diminta tes tanpa kata `TODO`.

## Penggunaan AI
- Alat yang dipakai: Antigravity (AI Coding Assistant)
- Bagian yang dibantu AI: Desain konstruktor exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`), tabel transisi `Peminjaman.ubahStatus`, logika `JadwalPeminjaman.ajukan`, dan pembuatan unit test keputusan mahasiswa (`KeputusanJadwalKuotaTest`).
- Prompt utama:
  1. "Baca `docs/minggu-09.md`, `docs/aturan-bisnis.md`, dan `Minggu09ExceptionTest.java`. Bantu rancang konstruktor exception domain agar pesannya menyebut informasi yang diminta tes dan tidak mengubah state objek saat terjadi error."
  2. "Jelaskan cara memodelkan transisi status `Peminjaman.ubahStatus` dengan `Map` + `EnumSet` agar mudah dibaca dan aman dari perubahan status yang tidak sah."
  3. "Bantu verifikasi aturan ambigu Minggu 9 (`DIAJUKAN` dalam kuota dan `DITOLAK`/`DIBATALKAN` di jadwal), catat di `docs/asumsi.md`, lalu buatkan tesnya di folder `mahasiswa/`."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Memastikan status `DITOLAK` dan `DIBATALKAN` dikecualikan di `bentrok()`, serta mempertahankan pengecekan batas waktu `[mulai, selesai)` agar konsisten dengan keputusan A-01 di `docs/asumsi.md`.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya menjaga konsistensi state (atomisitas di memori) dengan melakukan semua validasi dan melempar exception domain sebelum memodifikasi field atau koleksi objek.
