package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.PersetujuanDitolakException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-14: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan:
 * MethodArgumentNotValidException -> 400 dengan "kesalahan" per field;
 * IllegalArgumentException -> 400;
 * PersetujuanDitolakException -> 403;
 * Aset/Peminjam/Peminjaman TidakDitemukanException -> 404;
 * AsetSudahAda, PeminjamanBentrok, KuotaHabis, StatusTidakSah, IllegalStateException -> 409;
 * DataAksesException -> 409 (duplikat kode SQLState 23505) atau 503 (gangguan database).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String pesan = fieldError.getDefaultMessage() != null
                    ? fieldError.getDefaultMessage()
                    : "tidak valid";
            kesalahan.putIfAbsent(fieldError.getField(), pesan);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), "Validasi input gagal", kesalahan));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> tanganiArgumenTidakSah(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(PersetujuanDitolakException.class)
    public ResponseEntity<KesalahanApi> tanganiPersetujuanDitolak(PersetujuanDitolakException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new KesalahanApi(HttpStatus.FORBIDDEN.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler({
            AsetTidakDitemukanException.class,
            PeminjamanTidakDitemukanException.class,
            PeminjamTidakDitemukanException.class
    })
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(HttpStatus.NOT_FOUND.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler({
            AsetSudahAdaException.class,
            PeminjamanBentrokException.class,
            KuotaHabisException.class,
            StatusTidakSahException.class,
            IllegalStateException.class
    })
    public ResponseEntity<KesalahanApi> tanganiKonflik(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(HttpStatus.CONFLICT.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> tanganiDataAkses(DataAksesException ex) {
        Throwable sebab = ex.getCause();
        if (sebab instanceof SQLException sqlEx && "23505".equals(sqlEx.getSQLState())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new KesalahanApi(HttpStatus.CONFLICT.value(), "Data sudah ada di database", Map.of()));
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new KesalahanApi(HttpStatus.SERVICE_UNAVAILABLE.value(), ex.getMessage(), Map.of()));
    }
}
