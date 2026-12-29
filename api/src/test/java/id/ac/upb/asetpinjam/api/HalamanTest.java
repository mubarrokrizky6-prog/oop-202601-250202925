package id.ac.upb.asetpinjam.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.api.umum.Halaman;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week13")
class HalamanTest {

    @Test
    void memotongDanMemetakanHalamanDenganTypeSafe() {
        List<String> sumber = List.of("R-01", "R-02", "L-01", "L-02", "T-01");
        Halaman<String> halamanPertama = Halaman.dari(sumber, 0, 2);
        Halaman<Integer> panjangKode = halamanPertama.petakan(String::length);

        assertThat(halamanPertama.isi()).containsExactly("R-01", "R-02");
        assertThat(halamanPertama.totalElemen()).isEqualTo(5);
        assertThat(halamanPertama.totalHalaman()).isEqualTo(3);
        assertThat(panjangKode.isi()).containsExactly(4, 4);
    }

    @Test
    void halamanAtauUkuranTidakValidDitolak() {
        assertThatThrownBy(() -> Halaman.dari(List.of("A"), -1, 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Halaman.dari(List.of("A"), 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
