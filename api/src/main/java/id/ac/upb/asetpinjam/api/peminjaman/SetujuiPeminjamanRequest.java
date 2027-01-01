package id.ac.upb.asetpinjam.api.peminjaman;

/**
 * Badan permintaan opsional untuk menyetujui peminjaman (FR-4).
 * Peran yang diizinkan: RUANG/LAPTOP oleh PETUGAS atau ADMIN; ALAT_LAB oleh KEPALA_LAB atau ADMIN.
 */
public record SetujuiPeminjamanRequest(String peranPenyetuju) {
}
