package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan A-01 di docs/asumsi.md: peminjaman 09:00-11:00 dan 11:00-13:00
 * pada aset yang sama dianggap TIDAK bentrok.
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Ruang ruang = new Ruang("R-01", "Ruang Rapat", 20);
        Peminjam p1 = new Peminjam("P1", "Budi");
        Peminjam p2 = new Peminjam("P2", "Ani");

        Peminjaman pertama = new Peminjaman(
                "J-1", p1, ruang, LocalDateTime.of(2026, 3, 2, 9, 0), LocalDateTime.of(2026, 3, 2, 11, 0));
        Peminjaman kedua = new Peminjaman(
                "J-2", p2, ruang, LocalDateTime.of(2026, 3, 2, 11, 0), LocalDateTime.of(2026, 3, 2, 13, 0));

        jadwal.tambah(pertama);
        assertThat(jadwal.bentrok(kedua)).isFalse();
    }
}
