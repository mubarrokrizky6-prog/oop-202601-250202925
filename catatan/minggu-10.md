# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Mengerjakan pola Factory pada `AsetFactory.buat(...)`, pola Strategy pada `LayananDenda`, memperbaiki rumus `DendaProgresif` agar konsisten dengan asumsi setelah hari ke-7, melengkapi keputusan A-02 s.d. A-08 di `docs/asumsi.md`, menulis 8 unit test mandiri tambahan di `AturanMahasiswaTest.java` (total 12 `@Test` di folder `mahasiswa/`), serta menyusun laporan singkat di `docs/laporan-minggu-10.md`.

## Keputusan desain
- **Pola Factory (`AsetFactory`)**: Memusatkan konstruksi `Ruang`, `Laptop`, dan `AlatLab` dalam satu pintu dengan pembungkusan `NumberFormatException` dan kegagalan `TingkatRisiko.valueOf` menjadi `IllegalArgumentException`, serta tetap menjaga string asli `kode`/`nama` (hanya menolak spasi saja lewat validasi `Aset`).
- **Pola Strategy (`LayananDenda`)**: Menyuntikkan `AturanDenda` lewat konstruktor (`private final`) dan menolak `aturan == null` maupun `aset == null` dengan `IllegalArgumentException`.
- **Unit Test Mahasiswa (`docs/asumsi.md`)**: Menuliskan tes AAA untuk seluruh aturan ambigu (A-01 s.d. A-07) plus rumus `DendaProgresif` (A-08) karena kasus-kasus batas seperti pembulatan keterlambatan, aset rusak sebelum serah terima, dan validasi input factory paling berisiko menimbulkan bug bisnis.

## Kendala
Menemukan bug logika pada `DendaProgresif.java` (memanggil `aset.hitungDenda(hariTerlambat - 7)` untuk `tarifHarian`, bukan `aset.hitungDenda(1)`) dan memastikan `AsetFactory` tidak men-`trim()` `kode`/`nama` secara diam-diam saat menjaga format asli input.

## Penggunaan AI
- Alat yang dipakai: AI Coding Assistant (dipakai bertahap mengikuti alur Langkah 1–4 pada `docs/panduan/04-panduan-exception-pattern-test-minggu-09-10.md`).
- Bagian yang dibantu AI: Review rancangan Factory/Strategy, pengecekan konsistensi rumus `DendaProgresif`, serta perapihan struktur AAA (*Arrange–Act–Assert*) pada `AturanMahasiswaTest.java` dan `docs/laporan-minggu-10.md`.
- Prompt utama:
  1. "Saya sudah menentukan keputusan A-02 sampai A-08 di `docs/asumsi.md`. Sebelum menulis kode implementasi, bantu review apakah skenario unit test AAA di `mahasiswa/AturanMahasiswaTest.java` sudah mencakup seluruh aturan ambigu dan syarat minimal 8 tes pada `docs/panduan/04-panduan-exception-pattern-test-minggu-09-10.md`."
  2. "Berdasarkan Langkah 1 dan 2 di `docs/panduan/04-panduan-exception-pattern-test-minggu-09-10.md`, bantu periksa implementasi `AsetFactory.buat(...)` dan `LayananDenda`: apakah sudah melempar `IllegalArgumentException` saat atribut salah jumlah/angka rusak/enum tidak valid, serta menolak strategi atau aset `null`?"
  3. "Mengapa tes `dendaProgresifNaikSetelahHariKetujuhSesuaiAsumsi` di `Minggu10PatternTest` tidak cocok dengan `DendaProgresif.java` saya? Jelaskan perbedaannya baris per baris lalu tunjukkan perbaikannya."
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Menolak saran awal untuk langsung memakai `.trim()` pada parameter `kode` dan `nama` di `AsetFactory.buat`, karena aturan pada `Minggu10PatternTest` menuntut format asli `kode` dan `nama` tetap terjaga (hanya input yang seluruhnya spasi yang ditolak).
  - Menyesuaikan sendiri batas keputusan di `docs/asumsi.md` (seperti pembulatan hari ke bawah pada A-02 dan larangan `DIAJUKAN -> DIBATALKAN` pada A-06) agar sesuai keputusan pribadi dan aturan bisnis, bukan membiarkan AI mengarang asumsi baru.
- Satu hal yang saya pahami lebih baik sekarang: Pola Strategy membuat logika perhitungan denda terpisah bersih dari `LayananDenda` sehingga mudah diuji dan ditukar, sementara menulis unit test sesuai `docs/asumsi.md` sejak awal membantu menemukan bug rumus pada `DendaProgresif` lebih cepat.
