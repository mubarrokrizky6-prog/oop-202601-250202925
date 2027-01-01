package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Bentuk JSON respons peminjaman beserta detail pengembalian dan denda bila sudah dikembalikan. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        JenisAset jenisAset,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status,
        LocalDateTime waktuKembali,
        int hariTerlambat,
        long denda,
        Kondisi kondisiKembali,
        String skemaDenda) {

    public static PeminjamanResponse dari(Peminjaman p, DetailPengembalian detail) {
        return new PeminjamanResponse(
                p.getId(),
                p.getPeminjam().id(),
                p.getPeminjam().nama(),
                p.getAset().getKode(),
                p.getAset().getJenis(),
                p.getMulai(),
                p.getSelesai(),
                p.getStatus(),
                detail != null ? detail.waktuKembali() : null,
                detail != null ? detail.hariTerlambat() : 0,
                detail != null ? detail.denda() : 0L,
                detail != null ? detail.kondisiKembali() : null,
                detail != null ? detail.skemaDenda() : null);
    }
}
