package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.api.umum.Halaman;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * Minggu 12-14: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan aset tidak boleh null");
        }
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }
        if (permintaan.kode() != null && repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }

        String[] atribut = petakanAtribut(permintaan);
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut);
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** FR-1: cari aset berdasarkan kata kunci (kode/nama) dan/atau jenis aset. */
    public List<AsetResponse> cariDenganFilter(String kata, JenisAset jenis) {
        String kataKunci = (kata == null || kata.isBlank()) ? null : kata.trim().toLowerCase(Locale.ROOT);
        return repository.semua().stream()
                .filter(aset -> jenis == null || aset.getJenis() == jenis)
                .filter(aset -> kataKunci == null
                        || aset.getKode().toLowerCase(Locale.ROOT).contains(kataKunci)
                        || aset.getNama().toLowerCase(Locale.ROOT).contains(kataKunci))
                .map(AsetResponse::dari)
                .toList();
    }

    /** FR-1: perbarui nama, status, dan/atau kondisi aset yang sudah ada. */
    public AsetResponse perbarui(String kode, AsetUpdateRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan pembaruan aset tidak boleh null");
        }
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        if (permintaan.nama() != null) {
            aset.setNama(permintaan.nama());
        }
        if (permintaan.status() != null) {
            aset.setStatus(permintaan.status());
        }
        if (permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        simpanPerubahan(aset);
        return AsetResponse.dari(aset);
    }

    /** Memperbarui entitas aset ke penyimpanan aktif (JDBC update atau in-memory put). */
    public void simpanPerubahan(Aset aset) {
        if (repository instanceof AsetPerbarui pembaru) {
            pembaru.perbarui(aset);
        } else {
            repository.simpan(aset);
        }
    }

    public Halaman<AsetResponse> semuaHalaman(int halaman, int ukuran) {
        return Halaman.dari(repository.semua(), halaman, ukuran).petakan(AsetResponse::dari);
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private static String[] petakanAtribut(AsetRequest permintaan) {
        JenisAset jenis = permintaan.jenis();
        return switch (jenis) {
            case RUANG -> {
                if (permintaan.kapasitas() == null) {
                    throw new IllegalArgumentException("Kapasitas ruang wajib diisi");
                }
                yield new String[] {String.valueOf(permintaan.kapasitas())};
            }
            case LAPTOP -> new String[] {permintaan.spesifikasi(), permintaan.nomorInventaris()};
            case ALAT_LAB -> new String[] {permintaan.laboratorium(), permintaan.tingkatRisiko()};
        };
    }
}
