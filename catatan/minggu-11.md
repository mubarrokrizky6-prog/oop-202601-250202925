# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Menyiapkan konfigurasi database PostgreSQL 16 (salin `.env.example` ke `.env`, `docker compose up -d`, cek tabel `aset`, `peminjam`, dan `peminjaman` lewat `psql`, serta atur `DB_URL`, `DB_USER`, `DB_PASSWORD` di PowerShell), mengimplementasikan `JdbcAsetDAO` dan `JdbcPeminjamanDAO` di `core/src/main/java/id/ac/upb/asetpinjam/dao/`, mencatat keputusan pemetaan di `docs/asumsi.md` (A-09), dan menulis laporan di `docs/templates/laporan-minggu-11.md`.

## Keputusan desain
- Mempertahankan skema *Single Table Inheritance* bawaan (`sql/schema.sql`) pada satu tabel `aset` dengan kolom pembeda `jenis`, lalu mengisi kolom subclass yang tidak terpakai dengan `ps.setNull(..., Types.INTEGER / Types.VARCHAR)`.
- Pada `JdbcAsetDAO`, objek domain direkonstruksi lewat `AsetFactory.buat(...)` lalu status dan kondisinya dipulihkan dengan `setStatus` dan `setKondisi`.
- Pada `JdbcPeminjamanDAO.cariById`, data `peminjam` dimuat dalam satu query `JOIN peminjam`, objek `Aset` dimuat lewat `asetDao.cariByKode(...)`, dan statusnya dipulihkan menggunakan `setStatusDariPenyimpanan(...)` sesuai `docs/panduan/05-setting-postgresql-docker-dan-jdbc-minggu-11.md`.

## Kendala
Mengerti bahwa tes `Minggu11DaoTest` akan berstatus `Skipped: 10` jika variabel lingkungan `DB_URL` belum diatur di terminal aktif, sehingga harus memuat `.env` ke sesi PowerShell dan memastikan container `db` berstatus sehat terlebih dahulu. Selain itu, harus berhati-hati menangani parameter `Types.INTEGER` vs `Types.VARCHAR` pada `setNull` saat menyimpan jenis aset berbeda.

## Penggunaan AI
- Alat yang dipakai: AI Coding Assistant (mengikuti langkah 1–6 di `docs/panduan/05-setting-postgresql-docker-dan-jdbc-minggu-11.md`).
- Bagian yang dibantu AI: Review query `PreparedStatement` dan `try-with-resources` pada `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, pemetaan `ResultSet` lewat `AsetFactory`, serta troubleshooting env variable `DB_URL` agar `Minggu11DaoTest` tidak di-skip.
- Prompt utama:
  1. "Saya sudah menyalakan PostgreSQL lewat `docker compose up -d` dan memeriksa tabel `aset`, `peminjam`, `peminjaman` di `psql`. Bantu cek rancangan `JdbcAsetDAO` (simpan, cariByKode, semua, perbarui, hapus) agar memakai `PreparedStatement`, `try-with-resources`, membungkus `SQLException` ke `DataAksesException`, dan memakai `AsetFactory.buat(...)` sesuai `docs/panduan/05-setting-postgresql-docker-dan-jdbc-minggu-11.md`."
  2. "Pada `JdbcPeminjamanDAO.cariById`, lebih baik pakai `JOIN peminjam` atau query terpisah? Bantu buatkan implementasinya dengan `asetDao.cariByKode(...)`, `Timestamp.valueOf`, dan `setStatusDariPenyimpanan(...)`."
  3. "Kenapa saat menjalankan `mvn -pl core test -Dtest=Minggu11DaoTest` tesnya bisa ter-skip, dan bagaimana cara memuat `.env` ke PowerShell sesuai bagian 4 panduan Minggu 11?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Menolak saran awal untuk mengubah `sql/schema.sql` menjadi tiga tabel terpisah per subclass (Class Table Inheritance), karena skema satu tabel `aset` sudah disiapkan di repo dan cukup dipetakan via `setNull` serta dicatat di `docs/asumsi.md` (A-09).
  - Memastikan `perbarui(Aset)` hanya memperbarui kolom `nama`, `status`, dan `kondisi` sesuai kontrak `AsetDAO` tanpa menyentuh `kode` (primary key) atau kolom subclass yang bersifat immutable.
- Satu hal yang saya pahami lebih baik sekarang: Cara kerja pola DAO memisahkan SQL murni dari logika domain, mengapa `PreparedStatement` melindungi aplikasi dari SQL injection (input `"X'; DROP TABLE aset;--"` tersimpan sebagai data biasa), serta pentingnya memeriksa `Skipped: 0` saat menjalankan tes integrasi database.
