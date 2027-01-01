package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.config.Varian;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Minggu 14: pengujian integrasi lapisan API (FR-1 s.d. FR-7) pada profil default
 * tanpa memerlukan PostgreSQL eksternal.
 */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14PeminjamanApiTest {

    @Autowired
    private MockMvc mvc;

    private void buatRuang(String kode, String nama, int kapasitas) throws Exception {
        String json = """
                {"jenis":"RUANG","kode":"%s","nama":"%s","kapasitas":%d}
                """.formatted(kode, nama, kapasitas);
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    private void buatLaptop(String kode, String nama) throws Exception {
        String json = """
                {"jenis":"LAPTOP","kode":"%s","nama":"%s","spesifikasi":"i7/16GB","nomorInventaris":"INV-%s"}
                """.formatted(kode, nama, kode);
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    private void buatAlatLab(String kode, String nama) throws Exception {
        String json = """
                {"jenis":"ALAT_LAB","kode":"%s","nama":"%s","laboratorium":"Lab Kimia","tingkatRisiko":"TINGGI"}
                """.formatted(kode, nama);
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void fr1PerbaruiDanCariAsetDenganFilter() throws Exception {
        buatRuang("R-14A", "Aula Utama", 100);
        buatLaptop("L-14A", "ThinkPad X1");

        mvc.perform(put("/api/aset/R-14A")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Aula Barat\",\"kondisi\":\"RUSAK_RINGAN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Aula Barat"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_RINGAN"));

        mvc.perform(get("/api/aset").param("kata", "barat").param("jenis", "RUANG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].kode").value("R-14A"));
    }

    @Test
    void siklusPeminjamanLengkapDanDendaProgresif() throws Exception {
        buatLaptop("L-14B", "Laptop Praktikum");
        String ajukan = """
                {
                  "id":"PJ-14B",
                  "peminjamId":"P-01",
                  "asetKode":"L-14B",
                  "mulai":"2026-05-01T09:00:00",
                  "selesai":"2026-05-01T11:00:00"
                }
                """;
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(ajukan))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"));

        mvc.perform(post("/api/peminjaman/PJ-14B/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/PJ-14B/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(get("/api/aset/L-14B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        // Terlambat 10 hari penuh dengan skema PROGRESIF:
        // multiplier laptop = 2x, tarif harian = 2 * Varian.aktif().dendaPerHari
        // A-08: hari 1..7 flat + hari 8..10 (3 hari) tambahan => 13 * tarifHarian
        long tarifHarianLaptop = 2L * Varian.aktif().dendaPerHari;
        long dendaHarapan = 13L * tarifHarianLaptop;
        String kembali = """
                {
                  "kondisiKembali":"BAIK",
                  "waktuKembali":"2026-05-11T11:30:00",
                  "skemaDenda":"PROGRESIF"
                }
                """;
        mvc.perform(post("/api/peminjaman/PJ-14B/kembalikan").contentType(MediaType.APPLICATION_JSON).content(kembali))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.hariTerlambat").value(10))
                .andExpect(jsonPath("$.denda").value(dendaHarapan))
                .andExpect(jsonPath("$.skemaDenda").value("PROGRESIF"));

        mvc.perform(get("/api/aset/L-14B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERSEDIA"));

        // FR-7: laporan periode dan per jenis
        mvc.perform(get("/api/laporan/peminjaman")
                        .param("mulai", "2026-05-01")
                        .param("selesai", "2026-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPeminjaman").value(1))
                .andExpect(jsonPath("$.totalDenda").value(dendaHarapan))
                .andExpect(jsonPath("$.perJenis.LAPTOP").value(1))
                .andExpect(jsonPath("$.perStatus.DIKEMBALIKAN").value(1));

        mvc.perform(get("/api/laporan/peminjaman-per-jenis")
                        .param("mulai", "2026-05-01")
                        .param("selesai", "2026-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.LAPTOP").value(1));
    }

    @Test
    void bentrokJadwalDanBatasBerdampingan() throws Exception {
        buatRuang("R-14C", "Ruang Rapat", 20);
        String pertama = """
                {"id":"PJ-1","peminjamId":"P-01","asetKode":"R-14C","mulai":"2026-05-02T09:00:00","selesai":"2026-05-02T11:00:00"}
                """;
        String berdampingan = """
                {"id":"PJ-2","peminjamId":"P-01","asetKode":"R-14C","mulai":"2026-05-02T11:00:00","selesai":"2026-05-02T13:00:00"}
                """;
        String bentrok = """
                {"id":"PJ-3","peminjamId":"P-01","asetKode":"R-14C","mulai":"2026-05-02T10:00:00","selesai":"2026-05-02T12:00:00"}
                """;

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(pertama))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(berdampingan))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(bentrok))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void durasiRuangMelebihiBatasDitolak400() throws Exception {
        buatRuang("R-14D", "Ruang Seminar", 40);
        int batasJam = Varian.aktif().batasDurasiJam;
        String tepatBatas = """
                {"id":"PJ-OK","peminjamId":"P-01","asetKode":"R-14D","mulai":"2026-05-03T08:00:00","selesai":"2026-05-03T%02d:00:00"}
                """.formatted(8 + batasJam);
        String lewatBatas = """
                {"id":"PJ-OVER","peminjamId":"P-01","asetKode":"R-14D","mulai":"2026-05-04T08:00:00","selesai":"2026-05-04T%02d:01:00"}
                """.formatted(8 + batasJam);

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(tepatBatas))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(lewatBatas))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.pesan").exists());
    }

    @Test
    void alatLabHanyaBisaDisetujuiKepalaLabAtauAdmin() throws Exception {
        buatAlatLab("T-14E", "Spektrofotometer");
        String ajukan = """
                {"id":"PJ-LAB","peminjamId":"P-01","asetKode":"T-14E","mulai":"2026-05-05T09:00:00","selesai":"2026-05-05T12:00:00"}
                """;
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(ajukan))
                .andExpect(status().isCreated());

        // Default PETUGAS ditolak untuk ALAT_LAB
        mvc.perform(post("/api/peminjaman/PJ-LAB/setujui"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // KEPALA_LAB diizinkan
        mvc.perform(post("/api/peminjaman/PJ-LAB/setujui")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"peranPenyetuju\":\"KEPALA_LAB\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));
    }

    @Test
    void kuotaLaptopDanAsetRusakMembatalkanPengajuan() throws Exception {
        int kuota = Varian.aktif().kuotaLaptop;
        for (int i = 1; i <= kuota + 1; i++) {
            buatLaptop("L-Q" + i, "Laptop " + i);
            String ajukan = """
                    {"id":"PJ-Q%d","peminjamId":"P-01","asetKode":"L-Q%d","mulai":"2026-05-06T09:00:00","selesai":"2026-05-06T11:00:00"}
                    """.formatted(i, i);
            mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(ajukan))
                    .andExpect(status().isCreated());
        }
        // Setujui sejumlah kuota (berhasil)
        for (int i = 1; i <= kuota; i++) {
            mvc.perform(post("/api/peminjaman/PJ-Q" + i + "/setujui"))
                    .andExpect(status().isOk());
        }
        // Setujui yang melebihi kuota (409)
        mvc.perform(post("/api/peminjaman/PJ-Q" + (kuota + 1) + "/setujui"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // A-05: aset rusak sebelum serah terima membatalkan pengajuan DISETUJUI
        mvc.perform(put("/api/aset/L-Q1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RUSAK\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/peminjaman/PJ-Q1/pinjam"))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/peminjaman/PJ-Q1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIBATALKAN"));
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkanDanPengembalianRusakBerat() throws Exception {
        buatRuang("R-14F", "Ruang Uji", 10);
        String ajukan = """
                {"id":"PJ-14F","peminjamId":"P-01","asetKode":"R-14F","mulai":"2026-05-07T09:00:00","selesai":"2026-05-07T11:00:00"}
                """;
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(ajukan))
                .andExpect(status().isCreated());

        // A-06: DIAJUKAN -> DIBATALKAN tidak sah
        mvc.perform(post("/api/peminjaman/PJ-14F/batalkan"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mvc.perform(post("/api/peminjaman/PJ-14F/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-14F/pinjam")).andExpect(status().isOk());

        // A-02: terlambat 25 jam -> 1 hari denda FLAT (1 * 1 * dendaPerHari)
        String kembali = """
                {"kondisiKembali":"RUSAK_BERAT","waktuKembali":"2026-05-08T12:00:00","skemaDenda":"FLAT"}
                """;
        mvc.perform(post("/api/peminjaman/PJ-14F/kembalikan").contentType(MediaType.APPLICATION_JSON).content(kembali))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hariTerlambat").value(1))
                .andExpect(jsonPath("$.denda").value(Varian.aktif().dendaPerHari));

        // A-04: aset menjadi RUSAK dan RUSAK_BERAT
        mvc.perform(get("/api/aset/R-14F"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RUSAK"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_BERAT"));
    }
}
