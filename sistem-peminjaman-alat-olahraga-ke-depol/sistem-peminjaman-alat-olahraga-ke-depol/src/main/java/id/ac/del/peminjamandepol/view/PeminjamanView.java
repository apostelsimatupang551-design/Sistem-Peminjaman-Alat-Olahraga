package id.ac.del.peminjamandepol.view;

import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Peminjaman;
import java.util.List;

/**
 * Kontrak antarmuka View pada arsitektur MVC untuk aplikasi peminjaman alat olahraga.
 */
public interface PeminjamanView {

    String bacaInput(String prompt);

    void tampilkanPesan(String pesan);

    void tampilkanError(String pesanError);

    void tampilkanMenuUtama();

    void tampilkanMenuMahasiswa(String nim, String nama);

    void tampilkanMenuDepol(Depol depol);

    void tampilkanDaftarAlat(List<AlatOlahraga> daftarAlat);

    void tampilkanDaftarPeminjaman(List<Peminjaman> daftarPeminjaman);

    void tampilkanDetailPeminjaman(Peminjaman peminjaman);
}
