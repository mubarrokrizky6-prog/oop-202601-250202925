package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Badan permintaan untuk mengembalikan aset (FR-5 & FR-6).
 * {@code waktuKembali} opsional (default waktu saat ini) dan {@code skemaDenda} mendukung FLAT (default) atau PROGRESIF.
 */
public record KembalikanPeminjamanRequest(
        @NotNull(message = "Kondisi kembali wajib diisi") Kondisi kondisiKembali,
        LocalDateTime waktuKembali,
        String skemaDenda) {
}
