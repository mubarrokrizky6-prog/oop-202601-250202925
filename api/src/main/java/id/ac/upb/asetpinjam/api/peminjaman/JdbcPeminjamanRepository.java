package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: implementasi JDBC dari {@link PeminjamanRepository} yang membungkus {@link JdbcPeminjamanDAO}.
 * Hanya aktif pada profil {@code jdbc} agar tes profil default tetap berjalan tanpa database.
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private final JdbcPeminjamanDAO peminjamanDao;

    public JdbcPeminjamanRepository() {
        this(new JdbcPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru)));
    }

    public JdbcPeminjamanRepository(JdbcPeminjamanDAO peminjamanDao) {
        this.peminjamanDao = peminjamanDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        peminjamanDao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return peminjamanDao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        return peminjamanDao.semua();
    }

    @Override
    public List<Peminjaman> perAset(String asetKode) {
        return peminjamanDao.perAset(asetKode);
    }

    @Override
    public Optional<Peminjam> cariPeminjamById(String peminjamId) {
        return peminjamanDao.cariPeminjamById(peminjamId);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        return peminjamanDao.perbaruiStatus(id, status);
    }

    @Override
    public boolean simpanPengembalian(
            String id,
            StatusPeminjaman status,
            LocalDateTime waktuKembali,
            int hariTerlambat,
            long denda,
            Kondisi kondisiKembali,
            String skemaDenda) {
        return peminjamanDao.simpanPengembalian(
                id, status, waktuKembali, hariTerlambat, denda, kondisiKembali, skemaDenda);
    }

    @Override
    public Optional<DetailPengembalian> cariDetailPengembalian(String id) {
        return peminjamanDao.cariDetailPengembalian(id);
    }
}
