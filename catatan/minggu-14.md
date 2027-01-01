# Catatan Minggu 14: Integrasi Akhir dan Docker Compose

## Yang saya kerjakan
Menghubungkan seluruh lapisan aplikasi dari `controller -> service -> repository/DAO -> PostgreSQL 16` dengan membuat `JdbcAsetRepository` dan `JdbcPeminjamanRepository` (`@Profile("jdbc")`, `@Primary`), menambahkan endpoint siklus hidup peminjaman lengkap (FR-2 s.d. FR-6), memperluas endpoint aset (FR-1: ubah dan cari dengan filter) serta laporan periode/jenis (FR-7), memperluas `sql/schema.sql` dan `JdbcPeminjamanDAO`, menambahkan `Dockerfile` multi-stage, `.dockerignore`, dan memperluas `docker-compose.yml`, memperbarui `docs/asumsi.md` (A-12 s.d. A-15), UML (`docs/uml/class-diagram.md` dan `docs/uml/sequence-peminjaman.md`), laporan Minggu 14 (`docs/templates/laporan-minggu-14.md`), serta menambahkan tes `Minggu14PeminjamanApiTest`.

## Keputusan desain
- **Profil Spring `jdbc` + `@Primary` (A-12):** Menjaga `InMemoryAsetRepository` dan tes Minggu 12–13 tetap hijau tanpa database pada profil default, sekaligus mengaktifkan `JdbcAsetRepository` dan `JdbcPeminjamanRepository` secara otomatis di Docker Compose (`SPRING_PROFILES_ACTIVE=jdbc`).
- **Kolom pengembalian opsional & metode tambahan `JdbcPeminjamanDAO` (A-13):** Menyimpan `waktu_kembali`, `hari_terlambat`, `denda`, `kondisi_kembali`, dan `skema_denda` secara permanen tanpa mengubah interface `PeminjamanDAO` bawaan dosen.
- **FR-3 & FR-4 (A-14):** Batas durasi ruang diambil dari `Varian.aktif().batasDurasiJam` (4 jam untuk NIM `250202925`) dan peran persetujuan dibedakan (`RUANG`/`LAPTOP`: `PETUGAS`/`ADMIN`; `ALAT_LAB`: `KEPALA_LAB`/`ADMIN`).
- **FR-5 & FR-6 (A-15):** Pengembalian memakai `LayananDenda` (`DendaFlat` atau `DendaProgresif`), pembulatan keterlambatan ke bawah per 24 jam penuh (A-02), dan penandaan aset `RUSAK` bila kembali `RUSAK_BERAT` (A-04) serta pembatalan otomatis pengajuan `DISETUJUI` bila aset rusak sebelum serah terima (A-05).

## Kendala
1. Menghindari `NoUniqueBeanDefinitionException` dan menjaga tes Minggu 12–13 tetap lulus tanpa DB (diselesaikan dengan `@Profile("jdbc")` dan `@Primary`).
2. `AsetRepository` bawaan dosen tidak memiliki metode `perbarui` untuk `UPDATE` di JDBC (diselesaikan dengan antarmuka `AsetPerbarui` di modul `api`).
3. Ditemukan bahwa `docs/uml/sequence-peminjaman.md` sebelumnya berisi salinan `docs/aturan-bisnis.md` (diganti dengan diagram sequence Mermaid yang sebenarnya sesuai kode akhir).
4. Memastikan `docker-compose.yml` memakai host `db` (bukan `localhost`), `healthcheck` PostgreSQL, dan kredensial dari `.env`.

## Penggunaan AI
- Alat yang dipakai: AI Coding Assistant.
- Bagian yang dibantu AI: Implementasi `JdbcAsetRepository`, `JdbcPeminjamanRepository`, `PeminjamanController`, `PeminjamanService`, perluasan `AsetService`/`AsetController`/`LaporanController`/`GlobalExceptionHandler`/`JdbcPeminjamanDAO`, penyusunan `Dockerfile`, `.dockerignore`, `docker-compose.yml`, pembaruan UML/asumsi/laporan, dan pembuatan `Minggu14PeminjamanApiTest`.
- Prompt utama:
  1. "`docs/minggu-14.md` bantu saya mengerjakan ini dan sesuai dengan `docs/panduan/07-integrasi-akhir-dan-docker-compose-minggu-14.md` dan jangan langsung di commit"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Perubahan tidak langsung di-commit agar dapat diperiksa terlebih dahulu dan diuji langsung dengan Docker Desktop (`docker compose up --build`).
  - Kontrak kelas/interface bertanda `DISEDIAKAN dosen` (`AsetRepository`, `InMemoryAsetRepository`, `PeminjamanDAO`) tidak diubah.
- Satu hal yang saya pahami lebih baik sekarang: Cara memisahkan profil Spring (`jdbc` vs default) dengan `@Profile` dan `@Primary`, mengapa host database antar container Docker Compose harus memakai nama service (`db`) dengan `healthcheck`, serta bagaimana menyambungkan seluruh pola OOP (`Factory`, `Strategy`, `DAO`, `Repository`, `Service`, `Controller`) dalam satu alur end-to-end.
