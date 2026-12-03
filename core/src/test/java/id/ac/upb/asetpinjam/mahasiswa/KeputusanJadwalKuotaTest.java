package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes keputusan mahasiswa untuk Minggu 9 (A-07 di docs/asumsi.md):
 * - Status DIAJUKAN tidak dihitung dalam kuota laptop.
 * - Status DITOLAK dan DIBATALKAN tidak lagi menempati jadwal.
 */
@Tag("week9")
class KeputusanJadwalKuotaTest {

    private static LocalDateTime jam(int jam) {
        return LocalDateTime.of(2026, 3, 2, jam, 0);
    }

    @Test
    void diajukanTidakDihitungDalamKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = new Peminjam("P-100", "Sari");

        for (int i = 1; i <= kuota; i++) {
            Peminjaman diajukan = new Peminjaman(
                    "REQ-" + i, peminjam, new Laptop("L-" + i, "Laptop " + i, "i5", "INV-" + i), jam(8), jam(10));
            jadwal.ajukan(diajukan);
        }

        Peminjaman tambahan = new Peminjaman(
                "REQ-EXTRA", peminjam, new Laptop("L-EXTRA", "Laptop Extra", "i5", "INV-E"), jam(8), jam(10));
        assertThatCode(() -> jadwal.ajukan(tambahan)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Ruang ruang = new Ruang("R-01", "Ruang Seminar", 30);
        Peminjaman lama = new Peminjaman("J-1", new Peminjam("P-1", "Budi"), ruang, jam(9), jam(11));
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(lama);

        Peminjaman baru = new Peminjaman("J-2", new Peminjam("P-2", "Ani"), ruang, jam(9), jam(11));
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Ruang ruang = new Ruang("R-02", "Ruang Rapat", 15);
        Peminjaman lama = new Peminjaman("J-1", new Peminjam("P-1", "Budi"), ruang, jam(13), jam(15));
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(lama);

        Peminjaman baru = new Peminjaman("J-2", new Peminjam("P-2", "Ani"), ruang, jam(13), jam(15));
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }
}
