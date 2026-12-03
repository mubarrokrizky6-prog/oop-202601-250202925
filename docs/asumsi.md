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

## A-07: status DIAJUKAN dalam kuota dan DITOLAK/DIBATALKAN dalam jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal; `DIAJUKAN` tidak dihitung dalam kuota laptop.
- Alasan: Peminjaman yang sudah ditolak atau dibatalkan tidak jadi memakai aset sehingga slot waktunya harus terbuka untuk peminjam lain. Sementara itu, kuota laptop hanya membatasi laptop yang benar-benar aktif dipegang/dialokasikan (`DISETUJUI` atau `DIPINJAM`), sehingga pengajuan yang masih berstatus `DIAJUKAN` belum mengurangi kuota sampai disetujui petugas.
- Dampak ke kode: `JadwalPeminjaman.bentrok` melewati entri berstatus `DITOLAK` dan `DIBATALKAN`; `JadwalPeminjaman.ajukan` menghitung kuota hanya dari peminjaman berstatus `DISETUJUI` atau `DIPINJAM`.
- Tes yang membuktikan: `KeputusanJadwalKuotaTest.diajukanTidakDihitungDalamKuota`, `KeputusanJadwalKuotaTest.ditolakTidakMenempatiJadwal`, `KeputusanJadwalKuotaTest.dibatalkanTidakMenempatiJadwal`

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
