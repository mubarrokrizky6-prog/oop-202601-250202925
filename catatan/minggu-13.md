# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Menambahkan anotasi validasi Jakarta pada `AsetRequest` (`@NotNull`, `@NotBlank`) serta `@Valid` di `AsetController.buat`, melengkapi `GlobalExceptionHandler` untuk memetakan `MethodArgumentNotValidException` (400 + detail per field), `IllegalArgumentException` (400), `AsetTidakDitemukanException` (404), dan `AsetSudahAdaException` (409) ke format seragam `KesalahanApi`, mengimplementasikan `LaporanController.asetPerJenis()` memakai Java Stream (`Collectors.groupingBy` dan `Collectors.counting`), serta membuat kelas generik `Halaman<T>` beserta unit test-nya (`HalamanTest`) dan mencatat keputusan validasi di `docs/asumsi.md` (A-11).

## Keputusan desain
- **Validasi bertingkat (`AsetRequest` vs `AsetFactory`) (A-11):** Hanya `jenis` (`@NotNull`), `kode` (`@NotBlank`), dan `nama` (`@NotBlank`) yang diberi anotasi Jakarta di level record. Atribut kondisional per jenis (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) tidak diberi `@NotNull` di level field agar tidak saling memblokir saat jenis aset lain dikirim; pemeriksaan per jenis dan aturan domain (mis. `kapasitas: -5`) ditangani oleh `AsetService` dan `AsetFactory` yang melempar `IllegalArgumentException` ke `GlobalExceptionHandler`.
- **Generics (`Halaman<T>`):** Membuat record generik `Halaman<T>(List<T> isi, int halaman, int ukuran, long totalElemen, int totalHalaman)` dengan metode generik `dari(...)` dan `petakan(Function<? super T, ? extends R>)` serta menggunakannya di `AsetService.semuaHalaman`. Alasannya adalah untuk menjamin *type-safety* pada waktu kompilasi (menghindari `Object` atau casting manual) serta memungkinkan struktur paginasi yang sama dipakai ulang untuk berbagai DTO (mis. `Halaman<AsetResponse>` atau `Halaman<Peminjaman>`).

## Kendala
Menjaga agar handler `MethodArgumentNotValidException` mengisi map `kesalahan` per field secara aman meskipun ada field yang memiliki lebih dari satu error validasi (`putIfAbsent`), serta memastikan aturan domain seperti `kapasitas: -5` tidak tertahan di Bean Validation agar respons `400` tetap memuat `pesan` dari `IllegalArgumentException`.

## Penggunaan AI
- Alat yang dipakai: AI Coding Assistant (mengikuti bagian 5 pada `docs/panduan/06-setting-spring-boot-dan-rest-api-minggu-12-13.md`).
- Bagian yang dibantu AI: Penambahan anotasi validasi pada `AsetRequest`, pemetaan lengkap `KesalahanApi` di `GlobalExceptionHandler`, implementasi stream `Collectors.groupingBy` pada `LaporanController`, serta perancangan record generik `Halaman<T>`.
- Prompt utama:
  1. "Berdasarkan bagian 5 di `docs/panduan/06-setting-spring-boot-dan-rest-api-minggu-12-13.md`, bantu lengkapi `AsetRequest` dengan `@NotNull` dan `@NotBlank`, aktifkan `@Valid` di `AsetController.buat`, dan pastikan atribut kondisional per jenis tidak memblokir jenis aset lainnya."
  2. "Bantu implementasikan keempat `@ExceptionHandler` di `GlobalExceptionHandler` (`MethodArgumentNotValidException`, `IllegalArgumentException`, `AsetTidakDitemukanException`, `AsetSudahAdaException`) agar semuanya mengembalikan `KesalahanApi` dengan status HTTP 400/404/409 yang tepat."
  3. "Buatkan `LaporanController.asetPerJenis()` memakai Java Stream (`Collectors.groupingBy` + `Collectors.counting`) dan satu class generik `Halaman<T>` untuk membungkus hasil paginasi yang type-safe."
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Menolak saran untuk memasang `@Positive` pada field `kapasitas` di `AsetRequest`, karena jika divalidasi di level Bean Validation maka `kapasitas: -5` akan memicu `MethodArgumentNotValidException` alih-alih melewati validasi record menuju `AsetFactory`/`Ruang` (`IllegalArgumentException`) seperti alur aturan domain di `Minggu13LanjutanApiTest`.
  - Memastikan metode `petakan` pada `Halaman<T>` menggunakan wildcard `Function<? super T, ? extends R>` (prinsip PECS) agar lebih fleksibel saat transformasi tipe DTO.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan penanganan validasi sintaksis input (`@Valid` + `MethodArgumentNotValidException`) dengan validasi aturan domain (`IllegalArgumentException`), cara agregasi koleksi dengan `Collectors.groupingBy`, serta manfaat Generics untuk *type-safety* dan *reusability*.
