# Laporan Singkat Minggu 10: Design Pattern dan Testing

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-10 diimplementasikan dua *design pattern* pada modul `core/`: pola **Factory** melalui `AsetFactory.buat(...)` untuk sentralisasi pembuatan `Ruang`, `Laptop`, dan `AlatLab`, serta pola **Strategy** melalui `LayananDenda` yang menerima implementasi `AturanDenda` via konstruktor. Selain itu, ditambahkan rangkaian unit test mandiri di paket `id.ac.upb.asetpinjam.mahasiswa` untuk memverifikasi seluruh keputusan desain di `docs/asumsi.md`.

2. **Desain**:
   - **`AsetFactory` (Factory Method / Simple Factory)**: memvalidasi `jenis` dan `atribut` sebelum mendelegasikan instansiasi ke helper per jenis (`buatRuang`, `buatLaptop`, `buatAlatLab`). Kesalahan parsing angka (`NumberFormatException`) dan nilai enum (`TingkatRisiko`) dibungkus menjadi `IllegalArgumentException` agar kontrak error seragam, sementara format asli `kode` dan `nama` dipertahankan dan divalidasi oleh konstruktor `Aset`.
   - **`LayananDenda` (Strategy)**: menyimpan `AturanDenda` pada field `private final` dengan penolakan `null` di konstruktor maupun parameter `Aset` pada `hitung(...)`, sehingga strategi perhitungan denda (`DendaFlat`, `DendaProgresif`, atau strategi lain) dapat diganti tanpa mengubah `LayananDenda`.
   - **`DendaProgresif`**: diperbaiki agar tarif tambahan setelah hari ke-7 memakai tarif harian `aset.hitungDenda(1)` per hari tambahan (bukan dikalikan selisih hari dua kali).

3. **Hasil**:
   - Implementasi `AsetFactory`, `LayananDenda`, perbaikan `DendaProgresif`, pembaruan `docs/asumsi.md`, serta 12 `@Test` mandiri di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` (`BatasBentrokTest`, `KeputusanJadwalKuotaTest`, dan `AturanMahasiswaTest`) telah selesai ditulis dan siap diverifikasi dengan `.\scripts\uji.ps1`.

4. **Keputusan dan asumsi**:
   - Seluruh aturan ambigu pada `docs/aturan-bisnis.md` (**A-01** s.d. **A-07**) serta rumus `DendaProgresif` (**A-08**) telah didokumentasikan di `docs/asumsi.md` dan dibuktikan lewat unit test dengan pola AAA (*Arrange–Act–Assert*).
   - **Tes yang paling penting dan alasannya**:
     1. *Tes batas waktu bentrok & status `DITOLAK`/`DIBATALKAN` (`BatasBentrokTest`, `KeputusanJadwalKuotaTest`)*: paling krusial karena salah logika di sini bisa membuat jadwal ganda atau slot sah terkunci permanen.
     2. *Tes validasi transisi status & kuota (`diajukanTidakBisaLangsungDibatalkan`, `diajukanTidakDihitungDalamKuota`)*: menjaga konsistensi state domain dan kuota laptop sesuai varian NIM.
     3. *Tes Strategy & `DendaProgresif` (`dendaProgresifDanStrategiDendaBisaDitukar`)*: memastikan perhitungan uang/denda tidak menyimpang dan bug perkalian berlebih cepat tertangkap.
     4. *Tes validasi input `AsetFactory` (`asetFactoryMenolakAtributSalahJumlahAtauTidakValid`)*: mencegah data tidak valid masuk ke sistem sebelum menyentuh DAO/database di minggu berikutnya.

5. **Kendala dan solusi**:
   - Ditemukan ketidaksesuaian pada `DendaProgresif` di mana tarif harian tambahan sebelumnya memanggil `aset.hitungDenda(hariTerlambat - HARI_DENDA_FLAT)` yang menghasilkan pertumbuhan kuadratik alih-alih linier per hari tambahan. Hal ini berhasil terdeteksi berkat penulisan tes dan diperbaiki menjadi `aset.hitungDenda(1)`.
   - Menangani input `TingkatRisiko` huruf kecil (`"rendah"`, `"tinggi"`) dengan `.trim().toUpperCase()` di `AsetFactory` agar fleksibel namun tetap aman.

6. **Refleksi**:
   - Manfaat testing yang paling terasa adalah unit test berfungsi sebagai jaring pengaman nyata (*safety net*): bug pada `DendaProgresif` langsung terlihat begitu nilai harapan diuji terhadap rumus di `docs/asumsi.md`. Jika mengulang dari awal, saya akan menulis unit test berbasis AAA terlebih dahulu sebelum mengubah kode logika bisnis.
