package id.ac.upb.asetpinjam.api.peminjaman;

/** Dilempar saat peminjam dengan id tertentu tidak ditemukan (HTTP 404). */
public class PeminjamTidakDitemukanException extends RuntimeException {

    public PeminjamTidakDitemukanException(String id) {
        super("Peminjam tidak ditemukan: " + id);
    }
}
