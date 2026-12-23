package id.ac.upb.asetpinjam;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

@Tag("week10")
class Minggu10PatternTest {

    @Test
    void normalisasiAsetMenjagaFormatAsliDanMenolakSpasiSaja() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, " r-01 ", "  Ruang Seminar ", "40");
        assertThat(ruang.getKode()).isEqualTo(" r-01 ");
        assertThat(ruang.getNama()).isEqualTo("  Ruang Seminar ");

        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "   ", "Aula", "40"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ruang.setNama("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaProgresifNaikSetelahHariKetujuhSesuaiAsumsi() {
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "Laptop Praktikum", "i5/16GB", "INV-10");
        LayananDenda layananProgresif = new LayananDenda(new DendaProgresif());
        LayananDenda layananFlat = new LayananDenda(new DendaFlat());

        assertThat(layananProgresif.hitung(laptop, 7)).isEqualTo(layananFlat.hitung(laptop, 7));

        long tarifHarian = laptop.hitungDenda(1);
        long harapanHari10 = layananFlat.hitung(laptop, 10) + (3 * tarifHarian);
        assertThat(layananProgresif.hitung(laptop, 10)).isEqualTo(harapanHari10);
    }

    @Test
    void asetRusakBeratAtauSedangDipinjamTidakBisaDipinjam() {
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-10", "Mikroskop", "Lab Biologi", "tinggi");
        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
        assertThat(alat.bisaDipinjam()).isTrue();

        alat.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(alat.bisaDipinjam()).isFalse();

        alat.setKondisi(Kondisi.BAIK);
        alat.setStatus(StatusAset.DIPINJAM);
        assertThat(alat.bisaDipinjam()).isFalse();
    }

    @Test
    void layananDendaMenghitungSesuaiTarifVarianDanStrategi() {
        Aset ruang = new Ruang("R-10", "Ruang Rapat", 15);
        long tarifDasar = Varian.aktif().dendaPerHari;

        LayananDenda flat = new LayananDenda(new DendaFlat());
        assertThat(flat.hitung(ruang, 3)).isEqualTo(3L * tarifDasar);
        assertThatThrownBy(() -> flat.hitung(null, 3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda((aset, hari) -> 42L).hitung(a, 3)).isEqualTo(42L);
        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 3)).isEqualTo(a.hitungDenda(3));
        assertThat(new LayananDenda(new DendaProgresif()).hitung(a, 30)).isGreaterThan(a.hitungDenda(30));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null)).isInstanceOf(IllegalArgumentException.class);
    }

    /** Syarat tugas: minimal 8 tes milik Anda sendiri di folder mahasiswa/. */
    @Test
    void minimalDelapanTesBuatanSendiri() throws IOException {
        Path folder = Path.of("src", "test", "java", "id", "ac", "upb", "asetpinjam", "mahasiswa");
        Pattern anotasi = Pattern.compile("(?m)^\\s*@Test\\b");
        long jumlah;
        try (Stream<Path> berkas = Files.walk(folder)) {
            jumlah = berkas.filter(p -> p.toString().endsWith(".java"))
                    .mapToLong(p -> {
                        try {
                            return anotasi.matcher(Files.readString(p)).results().count();
                        } catch (IOException e) {
                            throw new IllegalStateException(e);
                        }
                    }).sum();
        }
        assertThat(jumlah).as("jumlah @Test di folder mahasiswa/ (belum termasuk yang @Disabled bawaan)").isGreaterThanOrEqualTo(9);
    }
}
