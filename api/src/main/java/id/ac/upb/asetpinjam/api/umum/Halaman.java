package id.ac.upb.asetpinjam.api.umum;

import java.util.List;
import java.util.function.Function;

/**
 * Minggu 13: kelas pembungkus hasil paginasi berbasis Generics.
 * Memberikan type-safety pada waktu kompilasi sehingga bisa dipakai ulang untuk
 * berbagai tipe data (mis. {@code Halaman<AsetResponse>} atau {@code Halaman<Peminjaman>})
 * tanpa perlu membuat kelas pembungkus terpisah per entitas atau casting manual.
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long totalElemen, int totalHalaman) {

    public static <T> Halaman<T> dari(List<T> semuaData, int halaman, int ukuran) {
        if (semuaData == null) {
            throw new IllegalArgumentException("Daftar data tidak boleh null");
        }
        if (halaman < 0 || ukuran <= 0) {
            throw new IllegalArgumentException("Nomor halaman harus >= 0 dan ukuran harus > 0");
        }
        long totalElemen = semuaData.size();
        int totalHalaman = (int) Math.ceil((double) totalElemen / ukuran);
        List<T> potongan = semuaData.stream()
                .skip((long) halaman * ukuran)
                .limit(ukuran)
                .toList();
        return new Halaman<>(potongan, halaman, ukuran, totalElemen, totalHalaman);
    }

    public <R> Halaman<R> petakan(Function<? super T, ? extends R> pemeta) {
        if (pemeta == null) {
            throw new IllegalArgumentException("Fungsi pemeta tidak boleh null");
        }
        List<R> hasil = isi.stream().<R>map(pemeta).toList();
        return new Halaman<>(hasil, halaman, ukuran, totalElemen, totalHalaman);
    }
}
