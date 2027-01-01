# Sequence Diagram — Pengajuan & Siklus Hidup Peminjaman (Minggu 14)

Diagram ini menggambarkan alur end-to-end pengajuan peminjaman melalui lapisan `controller -> service -> repository/DAO -> PostgreSQL`, termasuk percabangan `alt` untuk skenario sukses, batas durasi ruang terlampaui, dan jadwal bentrok/kuota habis.

```mermaid
sequenceDiagram
    actor Peminjam
    participant C as PeminjamanController
    participant S as PeminjamanService
    participant AR as AsetRepository (Jdbc)
    participant PR as PeminjamanRepository (Jdbc)
    participant J as JadwalPeminjaman
    participant DB as PostgreSQL 16

    Peminjam->>C: POST /api/peminjaman (AjukanPeminjamanRequest)
    C->>S: ajukan(permintaan)
    S->>AR: cariByKode(asetKode)
    AR->>DB: SELECT * FROM aset WHERE kode = ?
    DB-->>AR: data aset
    AR-->>S: Optional<Aset>

    S->>PR: cariPeminjamById(peminjamId)
    PR->>DB: SELECT id, nama FROM peminjam WHERE id = ?
    DB-->>PR: data peminjam
    PR-->>S: Optional<Peminjam>

    S->>S: validasi bisaDipinjam() & batasDurasiJam (RUANG)
    alt Durasi ruang > batasDurasiJam
        S-->>C: throw IllegalArgumentException
        C-->>Peminjam: 400 Bad Request (KesalahanApi)
    else Durasi valid
        S->>PR: semua()
        PR->>DB: SELECT ... FROM peminjaman JOIN peminjam
        DB-->>PR: daftar peminjaman aktif
        PR-->>S: List<Peminjaman>
        S->>J: muat ke JadwalPeminjaman(kuotaLaptop)
        S->>J: ajukan(baru)
        alt Jadwal bentrok atau kuota laptop habis
            J-->>S: throw PeminjamanBentrokException / KuotaHabisException
            S-->>C: dipetakan GlobalExceptionHandler
            C-->>Peminjam: 409 Conflict (KesalahanApi)
        else Tidak bentrok dan kuota aman
            J-->>S: valid
            S->>PR: simpan(baru)
            PR->>DB: INSERT INTO peminjaman (...)
            DB-->>PR: OK
            S-->>C: PeminjamanResponse (status: DIAJUKAN)
            C-->>Peminjam: 201 Created
        end
    end
```

## Ringkasan Transisi Setelah Pengajuan

```mermaid
sequenceDiagram
    actor Petugas
    participant C as PeminjamanController
    participant S as PeminjamanService
    participant D as LayananDenda (Strategy)
    participant DB as PostgreSQL 16

    Petugas->>C: POST /api/peminjaman/{id}/setujui (peranPenyetuju)
    C->>S: setujui(id, req)
    S->>S: validasiPeranPenyetuju(jenisAset, peran) & cek ulang kuota laptop
    S->>DB: UPDATE peminjaman SET status = 'DISETUJUI'
    C-->>Petugas: 200 OK (DISETUJUI)

    Petugas->>C: POST /api/peminjaman/{id}/pinjam
    C->>S: pinjam(id)
    S->>DB: UPDATE peminjaman SET status = 'DIPINJAM'
    S->>DB: UPDATE aset SET status = 'DIPINJAM'
    C-->>Petugas: 200 OK (DIPINJAM)

    Petugas->>C: POST /api/peminjaman/{id}/kembalikan (kondisiKembali, waktuKembali, skemaDenda)
    C->>S: kembalikan(id, req)
    S->>D: hitung(aset, hariTerlambat) [DendaFlat / DendaProgresif]
    D-->>S: total denda
    S->>DB: UPDATE aset SET kondisi = ?, status = ?
    S->>DB: UPDATE peminjaman SET status = 'DIKEMBALIKAN', waktu_kembali, denda, ...
    C-->>Petugas: 200 OK (DIKEMBALIKAN + rincian denda)
```
