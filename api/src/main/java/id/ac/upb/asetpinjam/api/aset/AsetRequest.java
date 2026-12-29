package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Minggu 13: validasi field umum memakai anotasi Jakarta, sedangkan atribut kondisional
 * per jenis divalidasi di AsetService dan AsetFactory agar tidak memblokir jenis aset lain.
 */
public record AsetRequest(
        @NotNull(message = "Jenis aset wajib diisi") JenisAset jenis,
        @NotBlank(message = "Kode aset tidak boleh kosong") String kode,
        @NotBlank(message = "Nama aset tidak boleh kosong") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}
