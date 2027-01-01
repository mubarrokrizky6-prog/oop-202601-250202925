package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanRepository;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO.DetailPengembalian;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13-14: laporan memakai Java Stream (FR-7). */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;
    private final PeminjamanRepository peminjamanRepository;

    public LaporanController(AsetRepository repository, PeminjamanRepository peminjamanRepository) {
        this.repository = repository;
        this.peminjamanRepository = peminjamanRepository;
    }

    /**
     * Jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}.
     * Menggunakan Java Stream dengan Collectors.groupingBy dan Collectors.counting.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(
                        aset -> aset.getJenis().name(),
                        Collectors.counting()));
    }

    /** FR-7: laporan peminjaman per periode (opsional) dengan rincian per jenis, per status, dan total denda. */
    @GetMapping("/peminjaman")
    public LaporanPeminjamanResponse laporanPeminjaman(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selesai) {
        if (mulai != null && selesai != null && selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh sebelum tanggal mulai");
        }
        List<Peminjaman> tersaring = saringPeriode(mulai, selesai);

        Map<String, Long> perJenis = tersaring.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getJenis().name(),
                        Collectors.counting()));
        Map<String, Long> perStatus = tersaring.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.counting()));
        long totalDenda = tersaring.stream()
                .mapToLong(p -> peminjamanRepository.cariDetailPengembalian(p.getId())
                        .map(DetailPengembalian::denda)
                        .orElse(0L))
                .sum();

        return new LaporanPeminjamanResponse(mulai, selesai, tersaring.size(), totalDenda, perJenis, perStatus);
    }

    /** FR-7: ringkasan jumlah peminjaman per jenis aset pada periode tertentu. */
    @GetMapping("/peminjaman-per-jenis")
    public Map<String, Long> peminjamanPerJenis(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selesai) {
        if (mulai != null && selesai != null && selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh sebelum tanggal mulai");
        }
        return saringPeriode(mulai, selesai).stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getJenis().name(),
                        Collectors.counting()));
    }

    private List<Peminjaman> saringPeriode(LocalDate mulai, LocalDate selesai) {
        return peminjamanRepository.semua().stream()
                .filter(p -> mulai == null || !p.getMulai().toLocalDate().isBefore(mulai))
                .filter(p -> selesai == null || !p.getMulai().toLocalDate().isAfter(selesai))
                .toList();
    }
}
