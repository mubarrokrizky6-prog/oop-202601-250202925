# Laporan Singkat Minggu 11: Persistensi Data: DAO dan JDBC

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-11 diimplementasikan lapisan akses data (DAO) berbasis JDBC untuk PostgreSQL 16 pada modul `core/`: `JdbcAsetDAO` dan `JdbcPeminjamanDAO`. Selain itu, lingkungan database lokal disiapkan menggunakan Docker Compose, berkas `.env` (dari `.env.example`), dan skema bawaan `sql/schema.sql` serta `sql/seed.sql`.

2. **Desain**:
   - **`JdbcAsetDAO`**: mengimplementasikan pola *Single Table Inheritance* pada satu tabel `aset` dengan kolom `jenis` sebagai pembeda. Kolom khusus subclass lain diisi `NULL` melalui `ps.setNull(..., Types.INTEGER / Types.VARCHAR)`. Saat membaca baris `ResultSet`, objek `Ruang`, `Laptop`, atau `AlatLab` direkonstruksi melalui `AsetFactory.buat(...)` lalu dipulihkan `status` dan `kondisi`-nya lewat `setStatus(...)` dan `setKondisi(...)`.
   - **`JdbcPeminjamanDAO`**: menyimpan `LocalDateTime` sebagai `Timestamp.valueOf(...)`, memuat data `Peminjam` melalui `JOIN peminjam`, memuat objek `Aset` melalui `asetDao.cariByKode(...)` (*Dependency Injection* lewat interface `AsetDAO`), dan memulihkan status tersimpan memakai `setStatusDariPenyimpanan(...)` agar tidak terbentur aturan transisi `ubahStatus(...)`.
   - **Keamanan & manajemen resource**: seluruh SQL ditempatkan hanya di dalam paket DAO, memakai `PreparedStatement` berparameter `?`, `try-with-resources`, dan membungkus seluruh `SQLException` ke `DataAksesException`.

3. **Hasil**:
   - Implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` serta catatan desain A-09 di `docs/asumsi.md` telah selesai ditulis dan siap diuji dengan `docker compose up -d`, pengaturan variabel lingkungan `DB_URL`, `DB_USER`, `DB_PASSWORD`, serta perintah `mvn -pl core test -Dtest=Minggu11DaoTest` / `.\scripts\uji.ps1 -Minggu 11` (memastikan `Skipped: 0`).

4. **Keputusan dan asumsi**:
   - Merujuk **A-09** di `docs/asumsi.md`: mempertahankan pemetaan satu tabel `aset` bawaan (`sql/schema.sql`) dan memuat `Peminjam` dengan `JOIN` di `JdbcPeminjamanDAO.cariById`.

5. **Kendala dan solusi**:
   - Menyadari bahwa `Minggu11DaoTest` memakai anotasi `@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")`, sehingga jika `DB_URL` belum di-export di terminal, Maven akan melewati seluruh tes (`Skipped: 10`). Solusinya adalah menyalakan PostgreSQL lewat `docker compose up -d` dan memuat variabel dari `.env` ke sesi terminal sebelum menjalankan tes.
   - Memastikan pemulihan status peminjaman dari database memakai `setStatusDariPenyimpanan(...)` dan bukan `ubahStatus(...)`, serta memetakan kolom kosong subclass dengan `Types.INTEGER` / `Types.VARCHAR` secara tepat saat `INSERT`.

6. **Refleksi**:
   - Pemisahan interface `AsetDAO` / `PeminjamanDAO` dengan implementasi JDBC serta pemakaian ulang `AsetFactory` membuat kode tetap bersih dan modular (logika bisnis tidak bercampur dengan query SQL). Selain itu, `PreparedStatement` terbukti langsung mencegah risiko SQL injection pada input kode aset berbahaya.
