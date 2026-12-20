package id.ac.del.peminjamandepol.support;

import id.ac.del.peminjamandepol.model.AlatOlahraga;
import id.ac.del.peminjamandepol.model.Depol;
import id.ac.del.peminjamandepol.model.Peminjaman;
import id.ac.del.peminjamandepol.view.PeminjamanView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Fake View untuk pengujian PeminjamanController tanpa interaksi konsol nyata.
 * Menyediakan antrean input terprogram dan merekam seluruh output View.
 */
public class PeminjamanViewPalsu implements PeminjamanView {

    private final Queue<String> antreanInput = new ArrayDeque<>();
    private final List<String> daftarPrompt = new ArrayList<>();
    private final List<String> daftarPesan = new ArrayList<>();
    private final List<String> daftarError = new ArrayList<>();
    private final List<List<AlatOlahraga>> daftarAlatDitampilkan = new ArrayList<>();
    private final List<List<Peminjaman>> daftarPeminjamanDitampilkan = new ArrayList<>();
    private final List<Peminjaman> detailPeminjamanDitampilkan = new ArrayList<>();

    public PeminjamanViewPalsu(String... inputs) {
        tambahInput(inputs);
    }

    public void tambahInput(String... inputs) {
        antreanInput.addAll(Arrays.asList(inputs));
    }

    @Override
    public String bacaInput(String prompt) {
        daftarPrompt.add(prompt);
        if (antreanInput.isEmpty()) {
            throw new IllegalStateException("Antrean input habis pada prompt: " + prompt);
        }
        return antreanInput.poll();
    }

    @Override
    public void tampilkanPesan(String pesan) {
        daftarPesan.add(pesan);
    }

    @Override
    public void tampilkanError(String pesanError) {
        daftarError.add(pesanError);
    }

    @Override
    public void tampilkanMenuUtama() {
        daftarPesan.add("MENU_UTAMA");
    }

    @Override
    public void tampilkanMenuMahasiswa(String nim, String nama) {
        daftarPesan.add("MENU_MAHASISWA:" + nim);
    }

    @Override
    public void tampilkanMenuDepol(Depol depol) {
        daftarPesan.add("MENU_DEPOL:" + depol.getIdDepol());
    }

    @Override
    public void tampilkanDaftarAlat(List<AlatOlahraga> daftarAlat) {
        daftarAlatDitampilkan.add(List.copyOf(daftarAlat));
    }

    @Override
    public void tampilkanDaftarPeminjaman(List<Peminjaman> daftarPeminjaman) {
        daftarPeminjamanDitampilkan.add(List.copyOf(daftarPeminjaman));
    }

    @Override
    public void tampilkanDetailPeminjaman(Peminjaman peminjaman) {
        detailPeminjamanDitampilkan.add(peminjaman);
    }

    public List<String> getDaftarPrompt() {
        return Collections.unmodifiableList(daftarPrompt);
    }

    public List<String> getDaftarPesan() {
        return Collections.unmodifiableList(daftarPesan);
    }

    public List<String> getDaftarError() {
        return Collections.unmodifiableList(daftarError);
    }

    public List<List<AlatOlahraga>> getDaftarAlatDitampilkan() {
        return Collections.unmodifiableList(daftarAlatDitampilkan);
    }

    public List<List<Peminjaman>> getDaftarPeminjamanDitampilkan() {
        return Collections.unmodifiableList(daftarPeminjamanDitampilkan);
    }

    public List<Peminjaman> getDetailPeminjamanDitampilkan() {
        return Collections.unmodifiableList(detailPeminjamanDitampilkan);
    }
}
