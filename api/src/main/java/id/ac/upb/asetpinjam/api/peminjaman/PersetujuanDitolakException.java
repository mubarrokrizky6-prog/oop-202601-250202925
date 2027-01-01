package id.ac.upb.asetpinjam.api.peminjaman;

/** Dilempar saat peran penyetuju tidak sesuai dengan jenis aset (FR-4, HTTP 403). */
public class PersetujuanDitolakException extends RuntimeException {

    public PersetujuanDitolakException(String pesan) {
        super(pesan);
    }
}
