package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: implementasi JDBC dari {@link AsetRepository} yang membungkus {@link JdbcAsetDAO}.
 *
 * <p>Hanya aktif pada profil Spring {@code jdbc} dan diberi {@code @Primary} agar diprioritaskan
 * di atas {@link InMemoryAsetRepository} tanpa merusak tes Minggu 12-13 (profil default).
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository, AsetPerbarui {

    private final AsetDAO asetDao;

    public JdbcAsetRepository() {
        this(new JdbcAsetDAO(Koneksi::baru));
    }

    public JdbcAsetRepository(AsetDAO asetDao) {
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Aset aset) {
        asetDao.simpan(aset);
    }

    @Override
    public void perbarui(Aset aset) {
        asetDao.perbarui(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return asetDao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return asetDao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return asetDao.hapus(kode);
    }
}
