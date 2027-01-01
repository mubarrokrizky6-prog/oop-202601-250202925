# Laporan Singkat Minggu 14: Integrasi Akhir dan Docker Compose

1. **Tujuan dan ruang lingkup**:
   Menyatukan seluruh lapisan aplikasi **Aset-Pinjam** (`controller -> service -> repository/DAO -> PostgreSQL 16`), menambahkan endpoint lengkap siklus hidup peminjaman, melengkapi kebutuhan fungsional **FR-1 s.d. FR-7**, menyiapkan `Dockerfile` multi-stage serta memperluas `docker-compose.yml` untuk menjalankan `db` dan `api` secara terintegrasi, dan memperbarui dokumentasi (`docs/asumsi.md` dan `docs/uml/`).

2. **Desain**:
   - **Lapisan Repository JDBC (`@Profile("jdbc")`, `@Primary`)**:
     - `JdbcAsetRepository` membungkus `JdbcAsetDAO(Koneksi::baru)` serta mengimplementasikan `AsetPerbarui` agar `AsetService` dapat memperbarui aset tanpa mengubah `AsetRepository` dan `InMemoryAsetRepository` bawaan dosen.
     - `JdbcPeminjamanRepository` membungkus `JdbcPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru))` dengan pasangan `InMemoryPeminjamanRepository` pada profil default.
   - **Siklus Peminjaman (`PeminjamanController` -> `PeminjamanService`)**:
     - Memakai ulang `JadwalPeminjaman`, `Peminjaman`, `LayananDenda` (`DendaFlat` / `DendaProgresif`), dan `Varian.aktif()` (untuk NIM `250202925`: tarif Rp5.000/hari, batas durasi ruang 4 jam, kuota laptop 1).
     - `PeminjamanController` bebas dari SQL dan aturan bisnis; seluruh validasi berada di `PeminjamanService` dan seluruh SQL tetap berada di `JdbcAsetDAO` / `JdbcPeminjamanDAO`.
   - **Containerisasi**:
     - `Dockerfile` multi-stage (`maven:3-eclipse-temurin-21` -> `eclipse-temurin:21-jre`) dengan `.dockerignore` agar `.env`, `target/`, dan `.git/` tidak ikut tersalin.
     - `docker-compose.yml` menjalankan `db` (PostgreSQL 16 dengan `healthcheck` dan named volume `pgdata`) serta `api` (`SPRING_PROFILES_ACTIVE=jdbc`, `DB_URL=jdbc:postgresql://db:5432/asetpinjam`, `depends_on: condition: service_healthy`).

3. **Status Pemenuhan FR-1 s.d. FR-7**:
   | Kode | Kebutuhan | Status | Catatan |
   |---|---|---|---|
   | FR-1 | Kelola aset: tambah, ubah, hapus, cari | Terpenuhi | `POST`, `GET` (dengan filter opsional `kata` & `jenis`), `GET /{kode}`, `PUT /{kode}`, `DELETE /{kode}`. |
   | FR-2 | Ajukan peminjaman | Terpenuhi | `POST /api/peminjaman` (`DIAJUKAN`). Belum ada endpoint CRUD peminjam terpisah; memakai data `peminjam` di database (seed `P-01`). |
   | FR-3 | Validasi pengajuan: bentrok, kuota, batas durasi | Terpenuhi | Memakai `JadwalPeminjaman` (bentrok + kuota laptop varian 1) dan batas durasi ruang varian 4 jam. |
   | FR-4 | Persetujuan sesuai jenis aset | Terpenuhi | `RUANG`/`LAPTOP`: `PETUGAS` atau `ADMIN`; `ALAT_LAB`: `KEPALA_LAB` atau `ADMIN` (`403` bila tidak berwenang). |
   | FR-5 | Serah terima dan pengembalian | Terpenuhi | `POST /{id}/pinjam`, `POST /{id}/kembalikan`, plus `tolak` dan `batalkan`. |
   | FR-6 | Hitung denda dengan aturan Strategy | Terpenuhi | `LayananDenda` dengan pilihan `skemaDenda` `FLAT` (`DendaFlat`) atau `PROGRESIF` (`DendaProgresif`). |
   | FR-7 | Laporan per periode dan per jenis | Terpenuhi | `GET /api/laporan/aset-per-jenis`, `GET /api/laporan/peminjaman?mulai=&selesai=`, `GET /api/laporan/peminjaman-per-jenis?mulai=&selesai=`. |

4. **Hasil**:
   - `.\scripts\uji.ps1 -Minggu 14` -> **BUILD SUCCESS**:
     - `asetpinjam-core`: `Tests run: 81, Failures: 0, Errors: 0, Skipped: 10` (`Minggu11DaoTest` dilewati karena `DB_URL` belum diatur / Docker Desktop belum aktif di lokal; akan berjalan otomatis pada CI GitHub dengan PostgreSQL 16).
     - `asetpinjam-api`: `Tests run: 22, Failures: 0, Errors: 0, Skipped: 0` (termasuk 7 tes baru `Minggu14PeminjamanApiTest` serta seluruh tes Minggu 12–13).
   - Validasi sintaks `docker compose config --quiet` -> exit code `0`.
   - Uji `docker compose up --build` end-to-end belum dijalankan karena Docker Desktop sedang tidak aktif dan berkas `.env` belum dibuat di mesin lokal.
   - Seluruh perubahan sengaja belum di-commit sesuai instruksi.

5. **Keputusan dan asumsi**:
   - Menjawab lengkap 7 aturan ambigu (`A-01` s.d. `A-07`) beserta tes masing-masing di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`.
   - Menambahkan `A-12` (profil Spring `jdbc` & `@Primary`), `A-13` (kolom pengembalian pada `sql/schema.sql`), `A-14` (batas durasi ruang & peran persetujuan per jenis aset), dan `A-15` (strategi denda & transisi status saat pengembalian/aset rusak).

6. **Kendala dan solusi**:
   1. **Potensi bentrok bean `AsetRepository` dan gagalnya tes Minggu 12–13**: Menambahkan `@Repository` begitu saja pada `JdbcAsetRepository` akan memicu `NoUniqueBeanDefinitionException` dan memaksa tes lama membutuhkan PostgreSQL. Solusinya adalah memakai `@Profile("jdbc")` dan `@Primary` sehingga tes lama tetap memakai `InMemoryAsetRepository` sementara Docker Compose mengaktifkan `jdbc`.
   2. **Kontrak `AsetRepository` bawaan dosen tidak memiliki metode `perbarui`**: Pembaruan status/kondisi aset saat serah terima, pengembalian, dan `PUT /api/aset/{kode}` membutuhkan perintah `UPDATE` di JDBC (bukan `INSERT`). Solusinya adalah menambah antarmuka kecil `AsetPerbarui` yang diimplementasikan `JdbcAsetRepository` tanpa mengubah berkas `AsetRepository.java` maupun `InMemoryAsetRepository.java`.
   3. **Menjaga kompatibilitas `Minggu11DaoTest` saat menambah metadata pengembalian**: Penambahan kolom `waktu_kembali`, `hari_terlambat`, `denda`, `kondisi_kembali`, dan `skema_denda` pada tabel `peminjaman` bisa mematahkan tes lama jika diwajibkan `NOT NULL` tanpa default. Solusinya adalah membuat kolom tersebut nullable atau ber-default serta menempatkan penyimpanan/pembacaan metadata di metode tambahan `JdbcPeminjamanDAO` tanpa mengubah `PeminjamanDAO.java`.
   4. **Perbedaan host database di dalam container**: Di dalam container `api`, `localhost:5432` menunjuk ke container `api` sendiri, bukan PostgreSQL. Solusinya adalah memakai `DB_URL=jdbc:postgresql://db:5432/asetpinjam` pada `docker-compose.yml` beserta `healthcheck` (`pg_isready`) dan `condition: service_healthy`.

7. **Refleksi**:
   - Bila mengulang dari awal, saya akan merancang antarmuka repository dan kebutuhan pembaruan/pencarian (`update`, filter periode, serta CRUD `peminjam`) sejak awal perancangan Minggu 11–12 agar kontrak antar modul `core` dan `api` lebih seragam tanpa perlu menambah antarmuka pendamping (`AsetPerbarui`).
