# Class Diagram — Aset-Pinjam (Minggu 14)

Diagram ini diperbarui untuk mencerminkan arsitektur lengkap sistem **Aset-Pinjam** pada modul `core` dan modul `api` (`controller -> service -> repository/DAO -> PostgreSQL`).

```mermaid
classDiagram
    direction TB

    namespace kontrak {
        class DapatDipinjam {
            <<interface>>
            +bisaDipinjam() boolean
        }
        class AturanDenda {
            <<interface>>
            +hitung(Aset aset, int hariTerlambat) long
        }
    }

    namespace model {
        class Aset {
            <<abstract>>
            -String kode
            -String nama
            -StatusAset status
            -Kondisi kondisi
            +bisaDipinjam() boolean
            +getJenis()* JenisAset
            +hitungDenda(int hariTerlambat)* long
        }
        class Ruang {
            -int kapasitas
            +getKapasitas() int
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class Laptop {
            -String spesifikasi
            -String nomorInventaris
            +getSpesifikasi() String
            +getNomorInventaris() String
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class AlatLab {
            -String laboratorium
            -TingkatRisiko tingkatRisiko
            +getLaboratorium() String
            +getTingkatRisiko() TingkatRisiko
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class Peminjam {
            <<record>>
            +String id
            +String nama
        }
        class Peminjaman {
            -String id
            -Peminjam peminjam
            -Aset aset
            -LocalDateTime mulai
            -LocalDateTime selesai
            -StatusPeminjaman status
            +setStatusDariPenyimpanan(StatusPeminjaman status) void
            +ubahStatus(StatusPeminjaman baru) void
        }
    }

    namespace core_layanan {
        class AsetFactory {
            +buat(JenisAset jenis, String kode, String nama, String... atribut)$ Aset
        }
        class JadwalPeminjaman {
            -List~Peminjaman~ daftar
            -int kuotaLaptop
            +tambah(Peminjaman p) void
            +bentrok(Peminjaman baru) boolean
            +ajukan(Peminjaman baru) void
            +semuaUrutMulai() List~Peminjaman~
        }
        class DendaFlat {
            +hitung(Aset aset, int hariTerlambat) long
        }
        class DendaProgresif {
            +hitung(Aset aset, int hariTerlambat) long
        }
        class LayananDenda {
            -AturanDenda aturan
            +LayananDenda(AturanDenda aturan)
            +hitung(Aset aset, int hariTerlambat) long
        }
        class Varian {
            +int dendaPerHari
            +int batasDurasiJam
            +int kuotaLaptop
            +aktif()$ Varian
        }
    }

    namespace dao {
        class AsetDAO {
            <<interface>>
            +simpan(Aset aset) void
            +cariByKode(String kode) Optional~Aset~
            +semua() List~Aset~
            +perbarui(Aset aset) void
            +hapus(String kode) boolean
        }
        class PeminjamanDAO {
            <<interface>>
            +simpan(Peminjaman peminjaman) void
            +cariById(String id) Optional~Peminjaman~
            +perbaruiStatus(String id, StatusPeminjaman status) boolean
        }
        class JdbcAsetDAO {
            -Supplier~Connection~ sumberKoneksi
        }
        class JdbcPeminjamanDAO {
            -Supplier~Connection~ sumberKoneksi
            -AsetDAO asetDao
            +semua() List~Peminjaman~
            +perAset(String asetKode) List~Peminjaman~
            +cariPeminjamById(String peminjamId) Optional~Peminjam~
            +simpanPengembalian(...) boolean
            +cariDetailPengembalian(String id) Optional~DetailPengembalian~
        }
        class Koneksi {
            +baru()$ Connection
        }
    }

    namespace api_aset {
        class AsetRepository {
            <<interface>>
            +simpan(Aset aset) void
            +cariByKode(String kode) Optional~Aset~
            +semua() List~Aset~
            +hapus(String kode) boolean
        }
        class AsetPerbarui {
            <<interface>>
            +perbarui(Aset aset) void
        }
        class InMemoryAsetRepository
        class JdbcAsetRepository {
            <<Profile: jdbc, Primary>>
            -AsetDAO asetDao
        }
        class AsetService {
            -AsetRepository repository
            +buat(AsetRequest) AsetResponse
            +cari(String) AsetResponse
            +cariDenganFilter(String, JenisAset) List~AsetResponse~
            +perbarui(String, AsetUpdateRequest) AsetResponse
            +simpanPerubahan(Aset) void
            +hapus(String) void
        }
        class AsetController
    }

    namespace api_peminjaman {
        class PeminjamanRepository {
            <<interface>>
            +simpan(Peminjaman) void
            +cariById(String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perAset(String) List~Peminjaman~
            +cariPeminjamById(String) Optional~Peminjam~
            +perbaruiStatus(String, StatusPeminjaman) boolean
            +simpanPengembalian(...) boolean
            +cariDetailPengembalian(String) Optional~DetailPengembalian~
        }
        class InMemoryPeminjamanRepository
        class JdbcPeminjamanRepository {
            <<Profile: jdbc, Primary>>
            -JdbcPeminjamanDAO peminjamanDao
        }
        class PeminjamanService {
            -PeminjamanRepository peminjamanRepository
            -AsetRepository asetRepository
            -AsetService asetService
            +ajukan(AjukanPeminjamanRequest) PeminjamanResponse
            +setujui(String, SetujuiPeminjamanRequest) PeminjamanResponse
            +tolak(String) PeminjamanResponse
            +batalkan(String) PeminjamanResponse
            +pinjam(String) PeminjamanResponse
            +kembalikan(String, KembalikanPeminjamanRequest) PeminjamanResponse
        }
        class PeminjamanController
    }

    namespace api_laporan_error {
        class LaporanController {
            -AsetRepository repository
            -PeminjamanRepository peminjamanRepository
            +asetPerJenis() Map~String, Long~
            +laporanPeminjaman(LocalDate, LocalDate) LaporanPeminjamanResponse
            +peminjamanPerJenis(LocalDate, LocalDate) Map~String, Long~
        }
        class GlobalExceptionHandler {
            <<RestControllerAdvice>>
        }
        class KesalahanApi {
            <<record>>
            +int status
            +String pesan
            +Map~String, String~ kesalahan
        }
        class Halaman~T~ {
            <<record>>
        }
    }

    Aset ..|> DapatDipinjam
    Ruang --|> Aset
    Laptop --|> Aset
    AlatLab --|> Aset

    DendaFlat ..|> AturanDenda
    DendaProgresif ..|> AturanDenda
    LayananDenda --> AturanDenda

    JdbcAsetDAO ..|> AsetDAO
    JdbcPeminjamanDAO ..|> PeminjamanDAO
    JdbcPeminjamanDAO --> AsetDAO
    JdbcAsetDAO ..> Koneksi
    JdbcPeminjamanDAO ..> Koneksi

    InMemoryAsetRepository ..|> AsetRepository
    JdbcAsetRepository ..|> AsetRepository
    JdbcAsetRepository ..|> AsetPerbarui
    JdbcAsetRepository --> AsetDAO
    AsetController --> AsetService
    AsetService --> AsetRepository
    AsetService ..> AsetFactory
    AsetService ..> Halaman

    InMemoryPeminjamanRepository ..|> PeminjamanRepository
    JdbcPeminjamanRepository ..|> PeminjamanRepository
    JdbcPeminjamanRepository --> JdbcPeminjamanDAO
    PeminjamanController --> PeminjamanService
    PeminjamanService --> PeminjamanRepository
    PeminjamanService --> AsetRepository
    PeminjamanService --> AsetService
    PeminjamanService ..> JadwalPeminjaman
    PeminjamanService ..> LayananDenda
    PeminjamanService ..> Varian

    LaporanController --> AsetRepository
    LaporanController --> PeminjamanRepository
    GlobalExceptionHandler ..> KesalahanApi
```

## Pemetaan Paket Lengkap

| Namespace pada Diagram | Paket Java Lengkap |
|---|---|
| `kontrak` | `id.ac.upb.asetpinjam.kontrak` |
| `model` | `id.ac.upb.asetpinjam.model` |
| `core_layanan` | `id.ac.upb.asetpinjam.{factory,jadwal,denda,config}` |
| `dao` | `id.ac.upb.asetpinjam.dao` |
| `api_aset` | `id.ac.upb.asetpinjam.api.aset` |
| `api_peminjaman` | `id.ac.upb.asetpinjam.api.peminjaman` |
| `api_laporan_error` | `id.ac.upb.asetpinjam.api.{laporan,error,umum}` |
