package id.ac.upb.asetpinjam.api.peminjaman;

/** Dilempar saat peminjaman dengan id tertentu tidak ditemukan (HTTP 404). */
public class PeminjamanTidakDitemukanException extends RuntimeException {

    public PeminjamanTidakDitemukanException(String id) {
        super("Peminjaman tidak ditemukan: " + id);
    }
}
