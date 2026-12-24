package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk PeminjamanDAO.
 * Aset dimuat lewat AsetDAO yang disuntikkan, sedangkan data peminjam di-JOIN dari tabel peminjam.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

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

    private static final String SQL_PERBARUI_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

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
                return Optional.of(peminjaman);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan id: " + id, e);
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
}
