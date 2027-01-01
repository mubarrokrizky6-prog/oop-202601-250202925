package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * Penyimpanan peminjaman di memori untuk profil default (tes Minggu 12-14 tanpa PostgreSQL).
 * Menyediakan peminjam awal P-01 agar selaras dengan sql/seed.sql.
 */
@Repository
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();
    private final Map<String, DetailPengembalian> detailPengembalian = new ConcurrentHashMap<>();
    private final Map<String, Peminjam> peminjam = new ConcurrentHashMap<>(Map.of(
            "P-01", new Peminjam("P-01", "Peminjam Contoh")));

    @Override
    public void simpan(Peminjaman p) {
        data.put(p.getId(), p);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        return data.values().stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId))
                .toList();
    }

    @Override
    public List<Peminjaman> perAset(String asetKode) {
        return data.values().stream()
                .filter(p -> p.getAset().getKode().equals(asetKode))
                .sorted(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId))
                .toList();
    }

    @Override
    public Optional<Peminjam> cariPeminjamById(String peminjamId) {
        return Optional.ofNullable(peminjam.get(peminjamId));
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        Peminjaman p = data.get(id);
        if (p == null) {
            return false;
        }
        p.setStatusDariPenyimpanan(status);
        return true;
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
        Peminjaman p = data.get(id);
        if (p == null) {
            return false;
        }
        p.setStatusDariPenyimpanan(status);
        detailPengembalian.put(
                id, new DetailPengembalian(waktuKembali, hariTerlambat, denda, kondisiKembali, skemaDenda));
        return true;
    }

    @Override
    public Optional<DetailPengembalian> cariDetailPengembalian(String id) {
        return Optional.ofNullable(detailPengembalian.get(id));
    }
}
