package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Unit test buatan mahasiswa untuk membuktikan keputusan di docs/asumsi.md (A-02 s.d. A-08)
 * serta kontrak pola Factory (AsetFactory) dan Strategy (LayananDenda).
 */
@Tag("week10")
class AturanMahasiswaTest {

    private static LocalDateTime jam(int jam) {
        return LocalDateTime.of(2026, 3, 2, jam, 0);
    }

    @Test
    void keterlambatanKurangDariSehariNolDendaDan25JamSatuHari() {
        // Arrange: A-02 pembulatan ke bawah per 24 jam penuh
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-02", "Laptop Lab", "i5/16GB", "INV-02");
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        int hariTerlambat1Menit = (int) Duration.ofMinutes(1).toDays();
        int hariTerlambat25Jam = (int) Duration.ofHours(25).toDays();

        // Act
        long denda1Menit = layanan.hitung(laptop, hariTerlambat1Menit);
        long denda25Jam = layanan.hitung(laptop, hariTerlambat25Jam);

        // Assert
        assertThat(denda1Menit).isZero();
        assertThat(denda25Jam).isEqualTo(2L * Varian.aktif().dendaPerHari);
    }

    @Test
    void peminjamSamaBolehPinjamAsetSamaDuaKaliAsalTidakBentrok() {
        // Arrange: A-03 satu peminjam meminjam ruang sama di sesi pagi dan sore
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam budi = new Peminjam("P-03", "Budi");
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-03", "Ruang Diskusi", "12");
        Peminjaman pagi = new Peminjaman("J-PAGI", budi, ruang, jam(8), jam(10));
        Peminjaman sore = new Peminjaman("J-SORE", budi, ruang, jam(13), jam(15));

        // Act & Assert
        assertThatCode(() -> {
            jadwal.ajukan(pagi);
            jadwal.ajukan(sore);
        }).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetRusakBeratTidakBisaDipinjamMeskiTersedia() {
        // Arrange: A-04 kondisi RUSAK_BERAT mencegah peminjaman ulang
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-04", "Spektrofotometer", "Lab Kimia", "TINGGI");
        assertThat(alat.bisaDipinjam()).isTrue();

        // Act
        alat.setKondisi(Kondisi.RUSAK_BERAT);

        // Assert
        assertThat(alat.getStatus()).isEqualTo(StatusAset.TERSEDIA);
        assertThat(alat.bisaDipinjam()).isFalse();
    }

    @Test
    void asetRusakSebelumSerahTerimaMembatalkanPengajuanDisetujui() {
        // Arrange: A-05 aset rusak sebelum serah terima
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-05", "Aula Mini", "40");
        Peminjaman pengajuan = new Peminjaman("J-05", new Peminjam("P-05", "Ani"), ruang, jam(9), jam(11));
        pengajuan.ubahStatus(StatusPeminjaman.DISETUJUI);

        // Act
        ruang.setStatus(StatusAset.RUSAK);
        pengajuan.ubahStatus(StatusPeminjaman.DIBATALKAN);

        // Assert
        assertThat(ruang.bisaDipinjam()).isFalse();
        assertThat(pengajuan.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        // Arrange: A-06 sesuai tabel transisi pasti, DIAJUKAN hanya bisa ke DISETUJUI atau DITOLAK
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-06", "Laptop", "i7/16GB", "INV-06");
        Peminjaman pengajuan = new Peminjaman("J-06", new Peminjam("P-06", "Rizki"), laptop, jam(10), jam(12));

        // Act & Assert
        assertThatThrownBy(() -> pengajuan.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(pengajuan.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void dendaProgresifDanStrategiDendaBisaDitukar() {
        // Arrange: A-08 rumus DendaProgresif & Strategy Pattern
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-08", "Osiloskop", "Lab Elektro", "SEDANG");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());

        // Act
        long dendaHari7Flat = flat.hitung(alat, 7);
        long dendaHari7Progresif = progresif.hitung(alat, 7);
        long dendaHari10Progresif = progresif.hitung(alat, 10);
        long dendaHari30Progresif = progresif.hitung(alat, 30);

        // Assert
        long tarifHarian = 4L * Varian.aktif().dendaPerHari;
        assertThat(dendaHari7Progresif).isEqualTo(dendaHari7Flat);
        assertThat(dendaHari10Progresif).isEqualTo((10L * tarifHarian) + (3L * tarifHarian));
        assertThat(dendaHari30Progresif).isGreaterThan(flat.hitung(alat, 30));
    }

    @Test
    void asetFactoryMembuatKetigaJenisDanMenghormatiVarian() {
        // Arrange & Act
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-10", "Ruang Kelas", "35");
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "Laptop", "Ryzen 5/16GB", "INV-10");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-10", "Mikroskop", "Lab Bio", "rendah");

        // Assert
        assertThat(ruang).isInstanceOf(Ruang.class);
        assertThat(((Ruang) ruang).getKapasitas()).isEqualTo(35);
        assertThat(laptop).isInstanceOf(Laptop.class);
        assertThat(((Laptop) laptop).getNomorInventaris()).isEqualTo("INV-10");
        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(TingkatRisiko.RENDAH);
        assertThat(ruang.hitungDenda(1)).isEqualTo(Varian.aktif().dendaPerHari);
    }

    @Test
    void asetFactoryMenolakAtributSalahJumlahAtauTidakValid() {
        // Assert: berbagai input tidak sah ke AsetFactory.buat
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "Nama"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "bukan-angka"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
