package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetService;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Minggu 14: orkestrasi seluruh alur peminjaman (FR-2 s.d. FR-6).
 * Memakai ulang JadwalPeminjaman, Peminjaman, Aset, LayananDenda, dan Varian dari modul core.
 */
@Service
public class PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final AsetRepository asetRepository;
    private final AsetService asetService;

    public PeminjamanService(
            PeminjamanRepository peminjamanRepository,
            AsetRepository asetRepository,
            AsetService asetService) {
        this.peminjamanRepository = peminjamanRepository;
        this.asetRepository = asetRepository;
        this.asetService = asetService;
    }

    /** FR-2 & FR-3: ajukan peminjaman dengan validasi kelayakan aset, batas durasi ruang, bentrok, dan kuota laptop. */
    public PeminjamanResponse ajukan(AjukanPeminjamanRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan peminjaman tidak boleh null");
        }
        Aset aset = asetRepository.cariByKode(permintaan.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.asetKode()));
        if (!aset.bisaDipinjam()) {
            throw new IllegalStateException(
                    "Aset " + aset.getKode() + " tidak dapat dipinjam (status=" + aset.getStatus()
                            + ", kondisi=" + aset.getKondisi() + ")");
        }
        Peminjam peminjam = peminjamanRepository.cariPeminjamById(permintaan.peminjamId())
                .orElseThrow(() -> new PeminjamTidakDitemukanException(permintaan.peminjamId()));

        String id = (permintaan.id() == null || permintaan.id().isBlank())
                ? "PJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT)
                : permintaan.id().trim();
        Peminjaman baru = new Peminjaman(id, peminjam, aset, permintaan.mulai(), permintaan.selesai());

        validasiBatasDurasiRuang(aset, permintaan.mulai(), permintaan.selesai());

        JadwalPeminjaman jadwal = muatJadwal(null);
        jadwal.ajukan(baru);

        peminjamanRepository.simpan(baru);
        return PeminjamanResponse.dari(baru, null);
    }

    /** Daftar seluruh peminjaman urut waktu mulai. */
    public List<PeminjamanResponse> semua() {
        return peminjamanRepository.semua().stream()
                .map(p -> PeminjamanResponse.dari(p, peminjamanRepository.cariDetailPengembalian(p.getId()).orElse(null)))
                .toList();
    }

    /** Ambil satu peminjaman berdasarkan id. */
    public PeminjamanResponse cari(String id) {
        Peminjaman p = ambilPeminjaman(id);
        DetailPengembalian detail = peminjamanRepository.cariDetailPengembalian(id).orElse(null);
        return PeminjamanResponse.dari(p, detail);
    }

    /** FR-4: setujui pengajuan sesuai jenis aset dan periksa ulang kuota laptop aktif. */
    public PeminjamanResponse setujui(String id, SetujuiPeminjamanRequest permintaan) {
        Peminjaman p = ambilPeminjaman(id);
        String peran = (permintaan == null || permintaan.peranPenyetuju() == null
                || permintaan.peranPenyetuju().isBlank())
                ? "PETUGAS"
                : permintaan.peranPenyetuju().trim().toUpperCase(Locale.ROOT);
        validasiPeranPenyetuju(p.getAset().getJenis(), peran);

        if (p.getAset().getJenis() == JenisAset.LAPTOP) {
            int kuota = Varian.aktif().kuotaLaptop;
            long aktif = peminjamanRepository.semua().stream()
                    .filter(item -> !item.getId().equals(p.getId()))
                    .filter(item -> item.getPeminjam().id().equals(p.getPeminjam().id()))
                    .filter(item -> item.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(item -> item.getStatus() == StatusPeminjaman.DISETUJUI
                            || item.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (aktif >= kuota) {
                throw new KuotaHabisException(p.getPeminjam().id(), kuota);
            }
        }

        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanRepository.perbaruiStatus(p.getId(), p.getStatus());
        return PeminjamanResponse.dari(p, null);
    }

    /** Tolak pengajuan peminjaman (DIAJUKAN -> DITOLAK). */
    public PeminjamanResponse tolak(String id) {
        Peminjaman p = ambilPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(p.getId(), p.getStatus());
        return PeminjamanResponse.dari(p, null);
    }

    /** Batalkan peminjaman yang sudah disetujui (DISETUJUI -> DIBATALKAN; DIAJUKAN ditolak sesuai A-06). */
    public PeminjamanResponse batalkan(String id) {
        Peminjaman p = ambilPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        peminjamanRepository.perbaruiStatus(p.getId(), p.getStatus());
        return PeminjamanResponse.dari(p, null);
    }

    /**
     * FR-5: serah terima aset (DISETUJUI -> DIPINJAM).
     * Sesuai A-05, bila aset berstatus RUSAK atau RUSAK_BERAT sebelum serah terima, pengajuan dibatalkan.
     */
    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = ambilPeminjaman(id);
        Aset aset = asetRepository.cariByKode(p.getAset().getKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(p.getAset().getKode()));

        if (aset.getStatus() == StatusAset.RUSAK || aset.getKondisi() == Kondisi.RUSAK_BERAT) {
            if (p.getStatus() == StatusPeminjaman.DISETUJUI) {
                p.ubahStatus(StatusPeminjaman.DIBATALKAN);
                peminjamanRepository.perbaruiStatus(p.getId(), p.getStatus());
            }
            throw new IllegalStateException(
                    "Aset " + aset.getKode() + " rusak sebelum serah terima; pengajuan dibatalkan (A-05)");
        }
        if (!aset.bisaDipinjam()) {
            throw new IllegalStateException("Aset " + aset.getKode() + " sedang tidak tersedia untuk diserahkan");
        }

        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        peminjamanRepository.perbaruiStatus(p.getId(), p.getStatus());

        aset.setStatus(StatusAset.DIPINJAM);
        asetService.simpanPerubahan(aset);

        return PeminjamanResponse.dari(p, null);
    }

    /**
     * FR-5 & FR-6: pengembalian aset dengan pencatatan kondisi dan perhitungan denda
     * menggunakan Strategy Pattern ({@link LayananDenda} + {@link DendaFlat}/{@link DendaProgresif}).
     */
    public PeminjamanResponse kembalikan(String id, KembalikanPeminjamanRequest permintaan) {
        if (permintaan == null || permintaan.kondisiKembali() == null) {
            throw new IllegalArgumentException("Kondisi kembali wajib diisi");
        }
        Peminjaman p = ambilPeminjaman(id);
        Aset aset = asetRepository.cariByKode(p.getAset().getKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(p.getAset().getKode()));

        LocalDateTime waktuKembali = permintaan.waktuKembali() != null
                ? permintaan.waktuKembali()
                : LocalDateTime.now();
        int hariTerlambat = hitungHariTerlambat(p.getSelesai(), waktuKembali);
        String skemaDenda = normalisasiSkemaDenda(permintaan.skemaDenda());
        AturanDenda aturan = pilihAturanDenda(skemaDenda);
        long denda = new LayananDenda(aturan).hitung(aset, hariTerlambat);

        if (hariTerlambat > 0 && p.getStatus() == StatusPeminjaman.DIPINJAM) {
            p.ubahStatus(StatusPeminjaman.TERLAMBAT);
        }
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);

        aset.setKondisi(permintaan.kondisiKembali());
        aset.setStatus(permintaan.kondisiKembali() == Kondisi.RUSAK_BERAT
                ? StatusAset.RUSAK
                : StatusAset.TERSEDIA);
        asetService.simpanPerubahan(aset);

        peminjamanRepository.simpanPengembalian(
                p.getId(),
                p.getStatus(),
                waktuKembali,
                hariTerlambat,
                denda,
                permintaan.kondisiKembali(),
                skemaDenda);

        DetailPengembalian detail = new DetailPengembalian(
                waktuKembali, hariTerlambat, denda, permintaan.kondisiKembali(), skemaDenda);
        return PeminjamanResponse.dari(p, detail);
    }

    private Peminjaman ambilPeminjaman(String id) {
        return peminjamanRepository.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    private JadwalPeminjaman muatJadwal(String kecualikanId) {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        for (Peminjaman ada : peminjamanRepository.semua()) {
            if (kecualikanId != null && kecualikanId.equals(ada.getId())) {
                continue;
            }
            jadwal.tambah(ada);
        }
        return jadwal;
    }

    private static void validasiBatasDurasiRuang(Aset aset, LocalDateTime mulai, LocalDateTime selesai) {
        if (aset.getJenis() == JenisAset.RUANG) {
            int batasJam = Varian.aktif().batasDurasiJam;
            Duration durasi = Duration.between(mulai, selesai);
            if (durasi.compareTo(Duration.ofHours(batasJam)) > 0) {
                throw new IllegalArgumentException(
                        "Durasi peminjaman ruang melebihi batas maksimal " + batasJam + " jam");
            }
        }
    }

    private static void validasiPeranPenyetuju(JenisAset jenis, String peran) {
        boolean sah = switch (jenis) {
            case RUANG, LAPTOP -> "PETUGAS".equals(peran) || "ADMIN".equals(peran);
            case ALAT_LAB -> "KEPALA_LAB".equals(peran) || "ADMIN".equals(peran);
        };
        if (!sah) {
            String syarat = (jenis == JenisAset.ALAT_LAB) ? "KEPALA_LAB atau ADMIN" : "PETUGAS atau ADMIN";
            throw new PersetujuanDitolakException(
                    "Peran " + peran + " tidak berwenang menyetujui " + jenis + " (harus " + syarat + ")");
        }
    }

    /** A-02: pembulatan ke bawah per 24 jam penuh (1 menit -> 0 hari, 25 jam -> 1 hari). */
    private static int hitungHariTerlambat(LocalDateTime selesai, LocalDateTime waktuKembali) {
        if (!waktuKembali.isAfter(selesai)) {
            return 0;
        }
        return (int) Duration.between(selesai, waktuKembali).toDays();
    }

    private static String normalisasiSkemaDenda(String skema) {
        if (skema == null || skema.isBlank()) {
            return "FLAT";
        }
        String hasil = skema.trim().toUpperCase(Locale.ROOT);
        if (!"FLAT".equals(hasil) && !"PROGRESIF".equals(hasil)) {
            throw new IllegalArgumentException("Skema denda tidak dikenali: " + skema + " (gunakan FLAT atau PROGRESIF)");
        }
        return hasil;
    }

    private static AturanDenda pilihAturanDenda(String skemaDenda) {
        return "PROGRESIF".equals(skemaDenda) ? new DendaProgresif() : new DendaFlat();
    }
}
