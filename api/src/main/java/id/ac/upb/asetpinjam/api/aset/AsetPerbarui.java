package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Aset;

/**
 * Kontrak tambahan untuk memperbarui aset yang sudah tersimpan tanpa mengubah
 * antarmuka {@link AsetRepository} bawaan dosen.
 */
public interface AsetPerbarui {

    void perbarui(Aset aset);
}
