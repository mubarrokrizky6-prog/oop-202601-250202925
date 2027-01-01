package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minggu 12-14. Kontrak HTTP:
 * POST   /api/aset                  -> 201 + AsetResponse
 * GET    /api/aset[?kata=&jenis=]   -> 200 + daftar AsetResponse
 * GET    /api/aset/{kode}           -> 200 + AsetResponse, atau 404
 * PUT    /api/aset/{kode}           -> 200 + AsetResponse, atau 404
 * DELETE /api/aset/{kode}           -> 204, atau 404
 * Controller TIDAK berisi logika bisnis atau SQL; panggil AsetService.
 */
@RestController
@RequestMapping("/api/aset")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buat(permintaan));
    }

    @GetMapping
    public List<AsetResponse> semua(
            @RequestParam(required = false) String kata,
            @RequestParam(required = false) JenisAset jenis) {
        if (kata == null && jenis == null) {
            return service.semua();
        }
        return service.cariDenganFilter(kata, jenis);
    }

    @GetMapping("/{kode}")
    public AsetResponse cari(@PathVariable String kode) {
        return service.cari(kode);
    }

    @PutMapping("/{kode}")
    public AsetResponse perbarui(@PathVariable String kode, @RequestBody AsetUpdateRequest permintaan) {
        return service.perbarui(kode, permintaan);
    }

    @DeleteMapping("/{kode}")
    public ResponseEntity<Void> hapus(@PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}
