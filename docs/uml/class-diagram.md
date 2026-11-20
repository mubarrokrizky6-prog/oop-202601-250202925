# Class Diagram — Aset-Pinjam

Diagram ini memodelkan struktur kelas sistem **Aset-Pinjam** secara konsisten dengan kode sumber pada `core/src/main/java/id/ac/upb/asetpinjam/`.

## Sumber Diagram

Berkas sumber Mermaid mentah: [`class-diagram.mmd`](./class-diagram.mmd).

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
            +Aset(String kode, String nama)
            +getKode() String
            +getNama() String
            +getStatus() StatusAset
            +getKondisi() Kondisi
            +setNama(String nama) void
            +setStatus(StatusAset status) void
            +setKondisi(Kondisi kondisi) void
            +bisaDipinjam() boolean
            +getJenis()* JenisAset
            +hitungDenda(int hariTerlambat)* long
            #hitungDendaDenganMultiplier(int hariTerlambat, long multiplier) long
            -validasiTidakKosong(String nilai, String namaField)$ void
        }
        class Ruang {
            -int kapasitas
            +Ruang(String kode, String nama, int kapasitas)
            +getKapasitas() int
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class Laptop {
            -String spesifikasi
            -String nomorInventaris
            +Laptop(String kode, String nama, String spesifikasi, String nomorInventaris)
            +getSpesifikasi() String
            +getNomorInventaris() String
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class AlatLab {
            -String laboratorium
            -TingkatRisiko tingkatRisiko
            +AlatLab(String kode, String nama, String laboratorium, TingkatRisiko tingkatRisiko)
            +getLaboratorium() String
            +getTingkatRisiko() TingkatRisiko
            +getJenis() JenisAset
            +hitungDenda(int hariTerlambat) long
        }
        class Peminjam {
            <<record>>
            -String id
            -String nama
            +Peminjam(String id, String nama)
            +id() String
            +nama() String
        }
        class Peminjaman {
            -String id
            -Peminjam peminjam
            -Aset aset
            -LocalDateTime mulai
            -LocalDateTime selesai
            -StatusPeminjaman status
            +Peminjaman(String id, Peminjam peminjam, Aset aset, LocalDateTime mulai, LocalDateTime selesai)
            +getId() String
            +getPeminjam() Peminjam
            +getAset() Aset
            +getMulai() LocalDateTime
            +getSelesai() LocalDateTime
            +getStatus() StatusPeminjaman
            +setStatusDariPenyimpanan(StatusPeminjaman status) void
            +ubahStatus(StatusPeminjaman baru) void
        }
        class JenisAset {
            <<enumeration>>
            RUANG
            LAPTOP
            ALAT_LAB
        }
        class StatusAset {
            <<enumeration>>
            TERSEDIA
            DIPINJAM
            RUSAK
        }
        class Kondisi {
            <<enumeration>>
            BAIK
            RUSAK_RINGAN
            RUSAK_BERAT
        }
        class StatusPeminjaman {
            <<enumeration>>
            DIAJUKAN
            DISETUJUI
            DITOLAK
            DIBATALKAN
            DIPINJAM
            TERLAMBAT
            DIKEMBALIKAN
        }
        class TingkatRisiko {
            <<enumeration>>
            RENDAH
            SEDANG
            TINGGI
        }
    }

    namespace denda {
        class DendaFlat {
            +hitung(Aset aset, int hariTerlambat) long
        }
        class DendaProgresif {
            -int HARI_DENDA_FLAT$
            +hitung(Aset aset, int hariTerlambat) long
        }
        class LayananDenda {
            +LayananDenda(AturanDenda aturan)
            +hitung(Aset aset, int hariTerlambat) long
        }
    }

    namespace katalog {
        class KatalogAset {
            -List~Aset~ daftar
            +tambah(Aset aset) void
            +semua() List~Aset~
            +cari(String kata) List~Aset~
            +cari(String kata, JenisAset jenis) List~Aset~
        }
    }

    namespace jadwal {
        class JadwalPeminjaman {
            -List~Peminjaman~ daftar
            -int kuotaLaptop
            +JadwalPeminjaman(int kuotaLaptop)
            #kuotaLaptop() int
            #daftarMutable() List~Peminjaman~
            +tambah(Peminjaman p) void
            +bentrok(Peminjaman baru) boolean
            +semuaUrutMulai() List~Peminjaman~
            +perAset() Map~String, List~Peminjaman~~
            +hapus(String id) boolean
            +ajukan(Peminjaman baru) void
        }
    }

    namespace config {
        class Varian {
            -int[] DENDA_PER_HARI$
            -int[] BATAS_DURASI_JAM$
            -int[] KUOTA_LAPTOP$
            -Varian aktif$
            +String nim
            +String nama
            +int dendaPerHari
            +int batasDurasiJam
            +int kuotaLaptop
            -Varian(String nim, String nama)
            +dariNim(String nim, String nama)$ Varian
            +aktif()$ Varian
        }
    }

    namespace factory {
        class AsetFactory {
            -AsetFactory()
            +buat(JenisAset jenis, String kode, String nama, String... atribut)$ Aset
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
            +JdbcAsetDAO(Supplier~Connection~ sumberKoneksi)
            +simpan(Aset aset) void
            +cariByKode(String kode) Optional~Aset~
            +semua() List~Aset~
            +perbarui(Aset aset) void
            +hapus(String kode) boolean
        }
        class JdbcPeminjamanDAO {
            -Supplier~Connection~ sumberKoneksi
            -AsetDAO asetDao
            +JdbcPeminjamanDAO(Supplier~Connection~ sumberKoneksi, AsetDAO asetDao)
            +simpan(Peminjaman peminjaman) void
            +cariById(String id) Optional~Peminjaman~
            +perbaruiStatus(String id, StatusPeminjaman status) boolean
        }
        class Koneksi {
            -Koneksi()
            +baru()$ Connection
        }
    }

    namespace exception {
        class AsetPinjamException {
            +AsetPinjamException(String pesan)
            +AsetPinjamException(String pesan, Throwable sebab)
        }
        class PeminjamanBentrokException {
            +PeminjamanBentrokException()
        }
        class KuotaHabisException {
            +KuotaHabisException()
        }
        class StatusTidakSahException {
            +StatusTidakSahException()
        }
        class DataAksesException {
            +DataAksesException(String pesan, Throwable sebab)
        }
    }

    Aset ..|> DapatDipinjam
    Ruang --|> Aset
    Laptop --|> Aset
    AlatLab --|> Aset

    Aset "1" --> "1" StatusAset : status
    Aset "1" --> "1" Kondisi : kondisi
    AlatLab "1" --> "1" TingkatRisiko : tingkatRisiko
    Aset ..> JenisAset : mengembalikan
    Aset ..> Varian : membaca tarif

    DendaFlat ..|> AturanDenda
    DendaProgresif ..|> AturanDenda
    DendaFlat ..> Aset : hitungDenda
    DendaProgresif ..> Aset : hitungDenda
    LayananDenda "1" --> "1" AturanDenda : memakai

    KatalogAset "1" o-- "0..*" Aset : menyimpan
    KatalogAset ..> JenisAset : memfilter

    Peminjaman "0..*" --> "1" Peminjam : peminjam
    Peminjaman "0..*" --> "1" Aset : aset
    Peminjaman "1" --> "1" StatusPeminjaman : status
    Peminjaman ..> StatusTidakSahException : melempar

    JadwalPeminjaman "1" o-- "0..*" Peminjaman : mengelola
    JadwalPeminjaman ..> PeminjamanBentrokException : melempar
    JadwalPeminjaman ..> KuotaHabisException : melempar

    AsetFactory ..> Aset : membuat
    AsetFactory ..> JenisAset : berdasarkan

    JdbcAsetDAO ..|> AsetDAO
    JdbcPeminjamanDAO ..|> PeminjamanDAO
    JdbcPeminjamanDAO "1" --> "1" AsetDAO : asetDao
    AsetDAO ..> Aset : mengelola
    PeminjamanDAO ..> Peminjaman : mengelola
    JdbcAsetDAO ..> DataAksesException : melempar
    JdbcPeminjamanDAO ..> DataAksesException : melempar
    Koneksi ..> DataAksesException : melempar

    PeminjamanBentrokException --|> AsetPinjamException
    KuotaHabisException --|> AsetPinjamException
    StatusTidakSahException --|> AsetPinjamException
    DataAksesException --|> AsetPinjamException
```

## Pemetaan Paket Lengkap

| Namespace pada Diagram | Paket Java Lengkap |
|---|---|
| `kontrak` | `id.ac.upb.asetpinjam.kontrak` |
| `model` | `id.ac.upb.asetpinjam.model` |
| `denda` | `id.ac.upb.asetpinjam.denda` |
| `katalog` | `id.ac.upb.asetpinjam.katalog` |
| `jadwal` | `id.ac.upb.asetpinjam.jadwal` |
| `config` | `id.ac.upb.asetpinjam.config` |
| `factory` | `id.ac.upb.asetpinjam.factory` |
| `dao` | `id.ac.upb.asetpinjam.dao` |
| `exception` | `id.ac.upb.asetpinjam.exception` |