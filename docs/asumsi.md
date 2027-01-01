# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab.

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok.
- Alasan: Rentang waktu diperlakukan sebagai interval setengah terbuka `[mulai, selesai)`. Jika peminjaman pertama selesai pukul 11:00 dan peminjaman berikutnya mulai tepat pukul 11:00, pemakaian tidak tumpang tindih sehingga jadwal dapat berurutan tanpa jeda wajib.
- Dampak ke kode: `JadwalPeminjaman.bentrok` menggunakan kondisi `baru.getMulai().isBefore(ada.getSelesai()) && baru.getSelesai().isAfter(ada.getMulai())`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai`

## A-02: pembulatan keterlambatan pada hitungDenda
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Sistem hanya mengenal hari bulat pada `hitungDenda`.)
- Keputusan: Pembulatan ke bawah per 24 jam penuh (1 menit -> 0 hari denda; 25 jam -> 1 hari denda).
- Alasan: Keterlambatan kurang dari 1 hari penuh dianggap masih dalam batas toleransi harian karena metode `hitungDenda(int hariTerlambat)` hanya menerima hari bulat non-negatif.
- Dampak ke kode: `Aset.hitungDenda(int)` dan `LayananDenda.hitung(Aset, int)` menerima `0` hari dengan hasil `0` dan kelipatan hari bulat `>= 1` secara linear.
- Tes yang membuktikan: `AturanMahasiswaTest.keterlambatanKurangDariSehariNolDendaDan25JamSatuHari`

## A-03: pinjam aset yang sama dua kali di hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama rentang waktunya tidak bentrok dan kuota laptop belum terlampaui.
- Alasan: Jika peminjam membutuhkan ruang atau alat pada sesi pagi dan sesi sore yang terpisah, penolakan otomatis akan menyulitkan pengguna padahal slot waktu di antaranya bebas.
- Dampak ke kode: `JadwalPeminjaman.bentrok` dan `JadwalPeminjaman.ajukan` hanya memeriksa aset yang sama + tumpang tindih waktu (bukan menolak hari yang sama).
- Tes yang membuktikan: `AturanMahasiswaTest.peminjamSamaBolehPinjamAsetSamaDuaKaliAsalTidakBentrok`

## A-04: kondisi aset memburuk saat pengembalian tanpa saksi
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Peminjam aktif terakhir tercatat sebagai penanggung jawab, dan aset dengan kondisi `RUSAK_BERAT` otomatis dilarang dipinjam kembali.
- Alasan: Di sistem peminjaman tanpa saksi, akuntabilitas dicatat dari kondisi sebelum serah terima (`BAIK`/`RUSAK_RINGAN`) dibanding kondisi saat kembali; mencegah peminjaman ulang saat `RUSAK_BERAT` menjaga keamanan peminjam berikutnya.
- Dampak ke kode: `Aset.setKondisi(Kondisi)` dan `Aset.bisaDipinjam()` mengembalikan `false` jika kondisi `RUSAK_BERAT`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakBeratTidakBisaDipinjamMeskiTersedia`

## A-05: pengajuan disetujui tetapi aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: Aset ditandai `StatusAset.RUSAK` (sehingga `bisaDipinjam()` menjadi `false`) dan peminjaman yang sudah `DISETUJUI` dibatalkan (`ubahStatus(StatusPeminjaman.DIBATALKAN)`).
- Alasan: Aset rusak tidak layak diserahterimakan, dan pembatalan pengajuan membebaskan kuota laptop peminjam serta slot jadwalnya.
- Dampak ke kode: `Aset.bisaDipinjam()` memeriksa `status == StatusAset.TERSEDIA`, dan `Peminjaman.ubahStatus` mengizinkan transisi `DISETUJUI -> DIBATALKAN`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakSebelumSerahTerimaMembatalkanPengajuanDisetujui`

## A-06: pembatalan mendadak dan pembatalan status DIAJUKAN
- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: Pembatalan mendadak tidak dikenai sanksi denda di model inti, dan `DIAJUKAN` tidak boleh langsung `DIBATALKAN` (hanya boleh ke `DISETUJUI` atau `DITOLAK`).
- Alasan: Menjaga konsistensi dengan diagram transisi pasti pada `docs/aturan-bisnis.md` sehingga `Peminjaman.ubahStatus` selalu melempar `StatusTidakSahException` untuk transisi `DIAJUKAN -> DIBATALKAN`.
- Dampak ke kode: `Peminjaman.TRANSISI_SAH` membatasi `DIAJUKAN` hanya ke `{DISETUJUI, DITOLAK}`.
- Tes yang membuktikan: `AturanMahasiswaTest.diajukanTidakBisaLangsungDibatalkan`

## A-07: status DIAJUKAN dalam kuota dan DITOLAK/DIBATALKAN dalam jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal; `DIAJUKAN` tidak dihitung dalam kuota laptop.
- Alasan: Peminjaman yang sudah ditolak atau dibatalkan tidak jadi memakai aset sehingga slot waktunya harus terbuka untuk peminjam lain. Sementara itu, kuota laptop hanya membatasi laptop yang benar-benar aktif dipegang/dialokasikan (`DISETUJUI` atau `DIPINJAM`), sehingga pengajuan yang masih berstatus `DIAJUKAN` belum mengurangi kuota sampai disetujui petugas.
- Dampak ke kode: `JadwalPeminjaman.bentrok` melewati entri berstatus `DITOLAK` dan `DIBATALKAN`; `JadwalPeminjaman.ajukan` menghitung kuota hanya dari peminjaman berstatus `DISETUJUI` atau `DIPINJAM`.
- Tes yang membuktikan: `KeputusanJadwalKuotaTest.diajukanTidakDihitungDalamKuota`, `KeputusanJadwalKuotaTest.ditolakTidakMenempatiJadwal`, `KeputusanJadwalKuotaTest.dibatalkanTidakMenempatiJadwal`

## Asumsi lain

## A-08: rumus DendaProgresif setelah hari ke-7
- Pertanyaan: Bagaimana tarif denda progresif meningkat saat keterlambatan melewati masa toleransi awal?
- Keputusan: Untuk hari ke-1 sampai ke-7 sama dengan `DendaFlat`; mulai hari ke-8 dan seterusnya ditambah biaya tambahan `1 * aset.hitungDenda(1)` untuk setiap hari setelah hari ke-7 (`dendaFlat + (hari - 7) * aset.hitungDenda(1)`).
- Alasan: Memberikan efek jera secara bertahap dan konsisten untuk keterlambatan lebih dari seminggu tanpa lonjakan ekstrem pada minggu pertama.
- Dampak ke kode: `DendaProgresif.hitung(Aset, int)` menggunakan konstanta `HARI_DENDA_FLAT = 7` dan `tarifHarian = aset.hitungDenda(1)`.
- Tes yang membuktikan: `AturanMahasiswaTest.dendaProgresifDanStrategiDendaBisaDitukar`

## A-09: pemetaan hierarki aset ke satu tabel database
- Pertanyaan: Bagaimana cara memetakan hierarki `Aset` (`Ruang`, `Laptop`, `AlatLab`) ke tabel PostgreSQL dan memuat `Peminjam` pada `JdbcPeminjamanDAO`?
- Keputusan: Tetap memakai skema bawaan *Single Table Inheritance* pada satu tabel `aset` dengan kolom diskriminator `jenis` dan kolom khusus subclass yang bernilai `NULL` bila tidak relevan, serta memakai `JOIN` ke tabel `peminjam` di `JdbcPeminjamanDAO.cariById`.
- Alasan: Skema `sql/schema.sql` sudah menyediakan struktur tabel tunggal yang rapi sehingga tidak perlu menambah tabel terpisah per subclass dan query CRUD tetap sederhana dengan `PreparedStatement`. Memakai `JOIN peminjam` menghindari query tambahan terpisah untuk mengambil nama peminjam.
- Dampak ke kode: `JdbcAsetDAO` (`isiAtributJenis` dengan `setNull(Types.INTEGER/VARCHAR)` dan `petakanAset` memakai `AsetFactory.buat` + `setStatus`/`setKondisi`) serta `JdbcPeminjamanDAO.cariById` (`JOIN peminjam`, `asetDao.cariByKode`, dan `setStatusDariPenyimpanan`).
- Tes yang membuktikan: `Minggu11DaoTest` (`simpanLaluCariRuang`, `simpanLaluCariLaptop`, `peminjamanDisimpanDanDibacaKembali`)

## A-10: pemetaan AsetRequest ke atribut AsetFactory
- Pertanyaan: Bagaimana memetakan komponen `AsetRequest` yang bertipe campuran (`Integer` dan `String` opsional per jenis) ke varargs `String... atribut` milik `AsetFactory.buat` ketika sebagian field bernilai `null`?
- Keputusan: Memetakan melalui helper `petakanAtribut(AsetRequest)` berdasarkan `permintaan.jenis()`: untuk `RUANG` memvalidasi `kapasitas != null` terlebih dahulu sebelum dikonversi dengan `String.valueOf(...)`, sedangkan untuk `LAPTOP` dan `ALAT_LAB` meneruskan pasangan field masing-masing (`[spesifikasi, nomorInventaris]` dan `[laboratorium, tingkatRisiko]`) agar divalidasi seragam oleh `AsetFactory.buat` menjadi `IllegalArgumentException`.
- Alasan: Jika `String.valueOf(null)` dipanggil langsung pada `Integer kapasitas`, hasilnya menjadi string `"null"` yang kurang bermakna sebelum parsing; pengecekan `kapasitas == null` menghasilkan pesan yang jelas serta mencegah `NullPointerException` tanpa menduplikasi logika konstruksi objek di service.
- Dampak ke kode: `AsetService.buat` dan `AsetService.petakanAtribut`.
- Tes yang membuktikan: `Minggu12AsetApiTest` (`membuatAsetMengembalikan201DanIsiAset`) serta `AturanMahasiswaTest.asetFactoryMenolakAtributSalahJumlahAtauTidakValid`.

## A-11: validasi Jakarta untuk atribut kondisional pada AsetRequest
- Pertanyaan: Anotasi validasi Jakarta mana yang dipakai untuk atribut `AsetRequest` yang bergantung pada `jenis` (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`)?
- Keputusan: Anotasi Jakarta (`@NotNull`, `@NotBlank`) hanya dipasang pada field wajib umum (`jenis`, `kode`, `nama`). Field kondisional per jenis dibiarkan tanpa `@NotNull`/`@NotBlank`/`@Positive` di record `AsetRequest`, sehingga pemeriksaannya tetap dilakukan berdasarkan `jenis` di `AsetService.petakanAtribut` dan `AsetFactory.buat` (yang melempar `IllegalArgumentException` lalu dipetakan ke HTTP `400` dengan `pesan`).
- Alasan: Jika anotasi `@NotNull` atau `@NotBlank` dipasang langsung pada `spesifikasi` atau `kapasitas` di `AsetRequest`, maka pengajuan `RUANG` akan ditolak Bean Validation karena `spesifikasi` bernilai `null`. Memisahkan validasi field umum (`MethodArgumentNotValidException` -> `kesalahan` per field) dan validasi aturan domain/per-jenis (`IllegalArgumentException` -> `pesan`) selaras dengan panduan Minggu 13.
- Dampak ke kode: `AsetRequest`, `AsetController.buat` (`@Valid`), dan `GlobalExceptionHandler`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest` (`kodeKosongDitolakDenganPesanPerField`, `jenisKosongDitolakDenganPesanPerField`, `aturanDomainYangDilanggarMenjadi400`).

## A-12: profil Spring `jdbc` dan `@Primary` untuk repository JDBC
- Pertanyaan: Bagaimana menyambungkan `JdbcAsetRepository` dan `JdbcPeminjamanRepository` ke PostgreSQL tanpa menimbulkan `NoUniqueBeanDefinitionException` dan tanpa merusak tes Minggu 12–13 yang memakai `@SpringBootTest` tanpa database?
- Keputusan: Memasang anotasi `@Profile("jdbc")` dan `@Primary` pada `JdbcAsetRepository` serta `JdbcPeminjamanRepository`, sedangkan `InMemoryAsetRepository` dan `InMemoryPeminjamanRepository` tetap aktif pada profil default.
- Alasan: Saat tes Minggu 12–13 (dan tes API profil default) berjalan, penyimpanan memori aktif sehingga setiap tes tetap cepat dan terisolasi. Saat aplikasi berjalan melalui `docker compose up` (`SPRING_PROFILES_ACTIVE=jdbc`), implementasi JDBC otomatis aktif dan diprioritaskan di atas implementasi memori tanpa mengubah kelas `InMemoryAsetRepository` yang disediakan dosen.
- Dampak ke kode: `JdbcAsetRepository`, `JdbcPeminjamanRepository`, `docker-compose.yml`, serta antarmuka tambahan `AsetPerbarui` agar `AsetService.simpanPerubahan` tetap mengikuti prinsip DIP tanpa mengubah `AsetRepository`.
- Tes yang membuktikan: `Minggu14PeminjamanApiTest` (profil default) dan pengujian `JdbcAsetRepository` / `JdbcPeminjamanRepository`.

## A-13: kolom tambahan pengembalian pada tabel `peminjaman`
- Pertanyaan: Bagaimana menyimpan informasi pengembalian aset (waktu kembali, hari terlambat, denda, kondisi saat kembali, dan skema denda) agar tidak hilang saat container `api` di-restart?
- Keputusan: Menambahkan kolom opsional/bernilai default (`waktu_kembali TIMESTAMP`, `hari_terlambat INTEGER NOT NULL DEFAULT 0`, `denda BIGINT NOT NULL DEFAULT 0`, `kondisi_kembali VARCHAR(20)`, `skema_denda VARCHAR(20)`) pada tabel `peminjaman` di `sql/schema.sql`, serta menambah metode `semua()`, `perAset(String)`, `cariPeminjamById(String)`, `simpanPengembalian(...)`, dan `cariDetailPengembalian(String)` di `JdbcPeminjamanDAO` tanpa mengubah interface `PeminjamanDAO` bawaan dosen.
- Alasan: Seluruh query SQL tetap terisolasi di kelas DAO, kompatibilitas penuh dengan `Minggu11DaoTest` terjaga (karena query `INSERT`/`SELECT` lama tetap sama), dan riwayat pengembalian serta total denda pada laporan periode (FR-7) tersimpan permanen di PostgreSQL.
- Dampak ke kode: `sql/schema.sql`, `JdbcPeminjamanDAO` (`DetailPengembalian`, `semua`, `perAset`, `cariPeminjamById`, `simpanPengembalian`, `cariDetailPengembalian`), `PeminjamanRepository`, dan `JdbcPeminjamanRepository`.
- Tes yang membuktikan: `Minggu14PeminjamanApiTest.siklusPeminjamanLengkapDanDendaProgresif`.

## A-14: batas durasi ruang dan peran persetujuan per jenis aset (FR-3 & FR-4)
- Pertanyaan: Bagaimana menegakkan batas durasi peminjaman ruang (`Varian.aktif().batasDurasiJam`, yaitu 4 jam untuk NIM berakhiran 5) dan kebijakan persetujuan sesuai jenis aset?
- Keputusan:
  1. Untuk `JenisAset.RUANG`, `PeminjamanService.ajukan` membandingkan `Duration.between(mulai, selesai)` dengan `Duration.ofHours(Varian.aktif().batasDurasiJam)`. Durasi tepat 4 jam diizinkan, sedangkan lebih dari 4 jam (misalnya 4 jam 1 menit) ditolak dengan `IllegalArgumentException` (HTTP `400`).
  2. Pada `POST /api/peminjaman/{id}/setujui`, field opsional `peranPenyetuju` divalidasi berdasarkan jenis aset: `RUANG` dan `LAPTOP` dapat disetujui oleh `PETUGAS` atau `ADMIN`; `ALAT_LAB` wajib disetujui oleh `KEPALA_LAB` atau `ADMIN` (bila body kosong, peran default adalah `PETUGAS`). Peran yang tidak berwenang melempar `PersetujuanDitolakException` (HTTP `403`).
- Alasan: Memenuhi kebutuhan fungsional FR-3 dan FR-4 sekaligus memanfaatkan parameter varian NIM secara nyata dan menjaga akses persetujuan `ALAT_LAB` lebih ketat karena memiliki atribut `tingkatRisiko`.
- Dampak ke kode: `PeminjamanService` (`validasiBatasDurasiRuang`, `validasiPeranPenyetuju`), `SetujuiPeminjamanRequest`, `PersetujuanDitolakException`, dan `GlobalExceptionHandler`.
- Tes yang membuktikan: `Minggu14PeminjamanApiTest.durasiRuangMelebihiBatasDitolak400`, `Minggu14PeminjamanApiTest.alatLabHanyaBisaDisetujuiKepalaLabAtauAdmin`.

## A-15: strategi denda saat pengembalian dan pembaruan status aset (FR-5 & FR-6)
- Pertanyaan: Bagaimana alur status peminjaman dan aset saat serah terima (`pinjam`) dan pengembalian (`kembalikan`)?
- Keputusan:
  1. Saat `pinjam`: bila aset berstatus `RUSAK` atau berkondisi `RUSAK_BERAT`, pengajuan `DISETUJUI` otomatis diubah menjadi `DIBATALKAN` dan disimpan sebelum mengembalikan HTTP `409` (konsisten dengan **A-05**). Bila aset sedang `DIPINJAM` oleh pihak lain, pengajuan tidak dibatalkan dan hanya ditolak dengan HTTP `409`. Jika tersedia, status peminjaman menjadi `DIPINJAM` dan status aset menjadi `DIPINJAM`.
  2. Saat `kembalikan`: keterlambatan dihitung dengan `Duration.between(selesai, waktuKembali).toDays()` (pembulatan ke bawah per 24 jam penuh, sesuai **A-02**). Bila `hariTerlambat > 0`, status berpindah `DIPINJAM -> TERLAMBAT -> DIKEMBALIKAN`. Denda dihitung melalui `LayananDenda` dengan pilihan strategi `FLAT` (default, `DendaFlat`) atau `PROGRESIF` (`DendaProgresif`). Kondisi aset diperbarui ke `kondisiKembali`; jika `RUSAK_BERAT` status aset menjadi `RUSAK`, selain itu kembali `TERSEDIA`.
- Alasan: Menjaga konsistensi mesin status `Peminjaman.TRANSISI_SAH`, menegakkan pola Strategy (`LayananDenda`), dan memastikan aset `RUSAK_BERAT` tidak dapat langsung dipinjam kembali.
- Dampak ke kode: `PeminjamanService.pinjam`, `PeminjamanService.kembalikan`, `KembalikanPeminjamanRequest`.
- Tes yang membuktikan: `Minggu14PeminjamanApiTest.siklusPeminjamanLengkapDanDendaProgresif`, `Minggu14PeminjamanApiTest.pengembalianRusakBeratMenandaiAsetRusakDanAsetRusakMembatalkanPengajuan`.
