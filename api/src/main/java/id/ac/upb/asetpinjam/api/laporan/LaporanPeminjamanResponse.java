package id.ac.upb.asetpinjam.api.laporan;

import java.time.LocalDate;
import java.util.Map;

/** Ringkasan laporan peminjaman per periode dan per jenis aset (FR-7). */
public record LaporanPeminjamanResponse(
        LocalDate periodeMulai,
        LocalDate periodeSelesai,
        long totalPeminjaman,
        long totalDenda,
        Map<String, Long> perJenis,
        Map<String, Long> perStatus) {
}
