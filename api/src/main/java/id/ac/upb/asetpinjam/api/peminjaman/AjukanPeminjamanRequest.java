package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Badan permintaan untuk mengajukan peminjaman baru (FR-2 & FR-3). */
public record AjukanPeminjamanRequest(
        String id,
        @NotBlank(message = "Id peminjam wajib diisi") String peminjamId,
        @NotBlank(message = "Kode aset wajib diisi") String asetKode,
        @NotNull(message = "Waktu mulai wajib diisi") LocalDateTime mulai,
        @NotNull(message = "Waktu selesai wajib diisi") LocalDateTime selesai) {
}
