package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11 & 14: implementasi JDBC untuk PeminjamanDAO.
 * Aset dimuat lewat AsetDAO yang disuntikkan, sedangkan data peminjam di-JOIN dari tabel peminjam.
 * Metode tambahan (semua, perAset, cariPeminjamById, simpanPengembalian, cariDetailPengembalian)
 * dipakai lapisan API Minggu 14 tanpa mengubah kontrak PeminjamanDAO bawaan dosen.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    /** Informasi pengembalian dan denda tambahan yang disimpan pada tabel peminjaman. */
    public record DetailPengembalian(
            LocalDateTime waktuKembali,
            int hariTerlambat,
            long denda,
            Kondisi kondisiKembali,
            String skemaDenda) {
    }

    private static final String SQL_SIMPAN = """
            INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_CARI_BY_ID = """
            SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama,
                   p.aset_kode, p.mulai, p.selesai, p.status
            FROM peminjaman p
            JOIN peminjam pm ON pm.id = p.peminjam_id
            WHERE p.id = ?
            """;

    private static final String SQL_SEMUA = """
            SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama,
                   p.aset_kode, p.mulai, p.selesai, p.status
            FROM peminjaman p
            JOIN peminjam pm ON pm.id = p.peminjam_id
            ORDER BY p.mulai ASC, p.id ASC
            """;

    private static final String SQL_PER_ASET = """
            SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama,
                   p.aset_kode, p.mulai, p.selesai, p.status
            FROM peminjaman p
            JOIN peminjam pm ON pm.id = p.peminjam_id
            WHERE p.aset_kode = ?
            ORDER BY p.mulai ASC, p.id ASC
            """;

    private static final String SQL_CARI_PEMINJAM = "SELECT id, nama FROM peminjam WHERE id = ?";

    private static final String SQL_PERBARUI_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

    private static final String SQL_SIMPAN_PENGEMBALIAN = """
            UPDATE peminjaman
            SET status = ?, waktu_kembali = ?, hari_terlambat = ?, denda = ?, kondisi_kembali = ?, skema_denda = ?
            WHERE id = ?
            """;

    private static final String SQL_CARI_DETAIL_PENGEMBALIAN = """
            SELECT waktu_kembali, hari_terlambat, denda, kondisi_kembali, skema_denda
            FROM peminjaman
            WHERE id = ?
            """;

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = Objects.requireNonNull(sumberKoneksi, "sumberKoneksi tidak boleh null");
        this.asetDao = Objects.requireNonNull(asetDao, "asetDao tidak boleh null");
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman: " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(petakanPeminjaman(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan id: " + id, e);
        }
    }

    /** Memuat seluruh peminjaman urut berdasarkan waktu mulai menaik. */
    public List<Peminjaman> semua() {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanPeminjaman(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar peminjaman", e);
        }
    }

    /** Memuat seluruh peminjaman untuk kode aset tertentu. */
    public List<Peminjaman> perAset(String asetKode) {
        if (asetKode == null) {
            return List.of();
        }
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PER_ASET)) {
            ps.setString(1, asetKode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakanPeminjaman(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca peminjaman untuk aset: " + asetKode, e);
        }
    }

    /** Mencari data peminjam berdasarkan id di tabel peminjam. */
    public Optional<Peminjam> cariPeminjamById(String peminjamId) {
        if (peminjamId == null || peminjamId.isBlank()) {
            return Optional.empty();
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_PEMINJAM)) {
            ps.setString(1, peminjamId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Peminjam(rs.getString("id"), rs.getString("nama")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam dengan id: " + peminjamId, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("Id dan status tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman: " + id, e);
        }
    }

    /** Memperbarui status beserta metadata pengembalian dan denda. */
    public boolean simpanPengembalian(
            String id,
            StatusPeminjaman status,
            LocalDateTime waktuKembali,
            int hariTerlambat,
            long denda,
            Kondisi kondisiKembali,
            String skemaDenda) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("Id dan status tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN_PENGEMBALIAN)) {
            ps.setString(1, status.name());
            if (waktuKembali != null) {
                ps.setTimestamp(2, Timestamp.valueOf(waktuKembali));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setInt(3, hariTerlambat);
            ps.setLong(4, denda);
            if (kondisiKembali != null) {
                ps.setString(5, kondisiKembali.name());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (skemaDenda != null) {
                ps.setString(6, skemaDenda);
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pengembalian peminjaman: " + id, e);
        }
    }

    /** Membaca metadata pengembalian (waktu kembali, hari terlambat, denda, kondisi, skema denda). */
    public Optional<DetailPengembalian> cariDetailPengembalian(String id) {
        if (id == null) {
            return Optional.empty();
        }
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_CARI_DETAIL_PENGEMBALIAN)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Timestamp ts = rs.getTimestamp("waktu_kembali");
                String kondisiStr = rs.getString("kondisi_kembali");
                DetailPengembalian detail = new DetailPengembalian(
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getInt("hari_terlambat"),
                        rs.getLong("denda"),
                        kondisiStr != null ? Kondisi.valueOf(kondisiStr) : null,
                        rs.getString("skema_denda"));
                return Optional.of(detail);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca detail pengembalian peminjaman: " + id, e);
        }
    }

    private Peminjaman petakanPeminjaman(ResultSet rs) throws SQLException {
        String peminjamanId = rs.getString("id");
        Peminjam peminjam = new Peminjam(
                rs.getString("peminjam_id"),
                rs.getString("peminjam_nama"));
        String asetKode = rs.getString("aset_kode");
        Aset aset = asetDao.cariByKode(asetKode)
                .orElseThrow(() -> new DataAksesException(
                        "Aset untuk peminjaman " + peminjamanId + " tidak ditemukan: " + asetKode,
                        null));
        LocalDateTime mulai = rs.getTimestamp("mulai").toLocalDateTime();
        LocalDateTime selesai = rs.getTimestamp("selesai").toLocalDateTime();
        StatusPeminjaman status = StatusPeminjaman.valueOf(rs.getString("status"));

        Peminjaman peminjaman = new Peminjaman(peminjamanId, peminjam, aset, mulai, selesai);
        peminjaman.setStatusDariPenyimpanan(status);
        return peminjaman;
    }
}
