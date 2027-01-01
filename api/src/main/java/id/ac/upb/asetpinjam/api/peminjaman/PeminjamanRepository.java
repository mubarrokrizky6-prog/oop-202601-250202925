package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak penyimpanan peminjaman untuk lapisan API (Minggu 14).
 * Memisahkan logika service dari detail implementasi memori atau JDBC/PostgreSQL.
 */
public interface PeminjamanRepository {

    void simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(String id);

    List<Peminjaman> semua();

    List<Peminjaman> perAset(String asetKode);

    Optional<Peminjam> cariPeminjamById(String peminjamId);

    boolean perbaruiStatus(String id, StatusPeminjaman status);

    boolean simpanPengembalian(
            String id,
            StatusPeminjaman status,
            LocalDateTime waktuKembali,
            int hariTerlambat,
            long denda,
            Kondisi kondisiKembali,
            String skemaDenda);

    Optional<DetailPengembalian> cariDetailPengembalian(String id);
}
