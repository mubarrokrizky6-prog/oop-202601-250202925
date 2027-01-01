package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;

/**
 * Badan permintaan untuk memperbarui atribut aset yang dapat diubah (FR-1):
 * nama, status, dan/atau kondisi. Field yang null dibiarkan seperti nilai sebelumnya.
 */
public record AsetUpdateRequest(String nama, StatusAset status, Kondisi kondisi) {
}
