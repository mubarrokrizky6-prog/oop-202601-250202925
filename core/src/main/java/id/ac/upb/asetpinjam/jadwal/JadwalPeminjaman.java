package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * Minggu 7: true jika {@code baru} bentrok dengan peminjaman yang masih aktif menempati jadwal
     * untuk ASET YANG SAMA. Peminjaman berstatus DITOLAK atau DIBATALKAN tidak menempati jadwal,
     * dan rentang yang bersentuhan di batas (selesai == mulai) dianggap tidak bentrok (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        String kodeAsetBaru = baru.getAset().getKode();
        for (Peminjaman ada : daftar) {
            if (ada.getStatus() == StatusPeminjaman.DITOLAK
                    || ada.getStatus() == StatusPeminjaman.DIBATALKAN) {
                continue;
            }
            if (!ada.getAset().getKode().equals(kodeAsetBaru)) {
                continue;
            }
            if (baru.getMulai().isBefore(ada.getSelesai())
                    && baru.getSelesai().isAfter(ada.getMulai())) {
                return true;
            }
        }
        return false;
    }

    /** Minggu 7: semua peminjaman, diurutkan menurut waktu mulai (menaik). */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<>(daftar);
        salinan.sort(Comparator.comparing(Peminjaman::getMulai));
        return salinan;
    }

    /** Minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> kelompok = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            kelompok.computeIfAbsent(p.getAset().getKode(), k -> new ArrayList<>()).add(p);
        }
        return kelompok;
    }

    /** Minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Minggu 9: periksa bentrok dan kuota laptop, lalu tambahkan jika valid.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            String idPeminjam = baru.getPeminjam().id();
            long laptopAktif = daftar.stream()
                    .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                            || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (laptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(idPeminjam, kuotaLaptop);
            }
        }
        daftar.add(baru);
    }
}
