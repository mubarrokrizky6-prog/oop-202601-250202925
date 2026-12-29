# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Mengimplementasikan endpoint REST dasar pada modul `api/`: `AsetController` (`POST /api/aset`, `GET /api/aset`, `GET /api/aset/{kode}`, `DELETE /api/aset/{kode}`), `AsetService` (pemetaan `AsetRequest` ke `AsetFactory.buat(...)` dan konversi ke `AsetResponse.dari(...)`), serta pemetaan `AsetTidakDitemukanException` menjadi HTTP `404` pada `GlobalExceptionHandler`. Selain itu, memastikan modul `core` terpasang di Maven lokal dan mencatat keputusan pemetaan `AsetRequest` di `docs/asumsi.md` (A-10).

## Keputusan desain
- **Pemisahan lapisan (Controller – Service – Repository):** `AsetController` hanya menangani HTTP status (`201 Created`, `200 OK`, `204 No Content`) dan parameter request tanpa logika bisnis. Semua pemetaan dan aturan pengaksesan `AsetRepository` (`InMemoryAsetRepository`) berada di `AsetService`.
- **Pemetaan `AsetRequest` ke `AsetFactory` (A-10):** Helper `petakanAtribut` memvalidasi `kapasitas != null` khusus untuk `RUANG` sebelum diubah ke `String.valueOf(...)` agar tidak mengirim teks `"null"`, lalu meneruskan array atribut sesuai jenis ke `AsetFactory.buat(...)`.
- **Global Exception Handling (`404`):** Menambahkan `@ExceptionHandler(AsetTidakDitemukanException.class)` di `GlobalExceptionHandler` agar `GET /api/aset/{kode}` dan `DELETE /api/aset/{kode}` yang tidak ditemukan mengembalikan HTTP `404` dalam bentuk `KesalahanApi`.

## Kendala
Memahami ketergantungan multi-modul Maven di mana perubahan pada modul `core` (`AsetFactory`, `JdbcAsetDAO`, dll.) perlu di-install ke `~/.m2` dengan `mvn -pl core install -DskipTests` sebelum menjalankan `mvn -pl api spring-boot:run`, serta menangani field opsional `AsetRequest` yang bernilai `null` agar tidak memicu `NullPointerException`.

## Penggunaan AI
- Alat yang dipakai: AI Coding Assistant (mengikuti bagian 1–4 pada `docs/panduan/06-setting-spring-boot-dan-rest-api-minggu-12-13.md`).
- Bagian yang dibantu AI: Rancangan `AsetController`, pemetaan `AsetRequest` ke `AsetFactory` di `AsetService`, serta handler `404` di `GlobalExceptionHandler`.
- Prompt utama:
  1. "Berdasarkan bagian 1 dan 4 di `docs/panduan/06-setting-spring-boot-dan-rest-api-minggu-12-13.md`, bantu buat `AsetController` tanpa logika bisnis untuk endpoint `POST /api/aset` (201), `GET /api/aset`, `GET /api/aset/{kode}`, dan `DELETE /api/aset/{kode}` (204)."
  2. "Bantu rancang `AsetService.buat(AsetRequest)` yang memetakan `AsetRequest` ke `AsetFactory.buat(...)` untuk `RUANG`, `LAPTOP`, dan `ALAT_LAB` dengan penanganan nilai `null` yang rapi (khususnya `Integer kapasitas`), serta siapkan pengecekan kode ganda dengan `AsetSudahAdaException`."
  3. "Kenapa `GET /api/aset/TIDAK-ADA` bisa melempar error 500 jika hanya melempar `AsetTidakDitemukanException`, dan bagaimana menambahkan `@ExceptionHandler` minimal di `GlobalExceptionHandler` untuk memetakannya ke HTTP 404 dengan `KesalahanApi`?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  - Menolak saran untuk memodifikasi `InMemoryAsetRepository` atau menggantinya ke `JdbcAsetDAO` sekarang, karena sesuai panduan Minggu 12 penyimpanan masih memakai `InMemoryAsetRepository` dan integrasi JDBC baru dilakukan pada Minggu 14.
  - Menjaga agar `GlobalExceptionHandler` di Minggu 12 tetap fokus pada pemetaan `404` (`AsetTidakDitemukanException`), sementara validasi `@Valid` (`400`) dan `409` (`AsetSudahAdaException`) dituntaskan sesuai jadwal Minggu 13.
- Satu hal yang saya pahami lebih baik sekarang: Cara Spring Boot melakukan Dependency Injection lewat konstruktor antara `@RestController`, `@Service`, dan `@Repository`, serta cara `@RestControllerAdvice` mengubah exception domain menjadi respons HTTP JSON yang konsisten.
