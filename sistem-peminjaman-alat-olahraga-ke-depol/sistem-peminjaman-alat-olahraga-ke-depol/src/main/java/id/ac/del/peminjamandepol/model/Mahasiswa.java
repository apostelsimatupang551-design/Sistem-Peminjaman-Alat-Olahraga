package id.ac.del.peminjamandepol.model;

import java.util.Objects;

/**
 * Entitas Mahasiswa sebagai pihak peminjam perlengkapan olahraga di Institut Teknologi Del.
 */
public class Mahasiswa {

    private final String nim;
    private String nama;
    private String prodi;
    private String noTelepon;

    public Mahasiswa(String nim, String nama, String prodi, String noTelepon) {
        this.nim = nim;
        this.nama = nama;
        this.prodi = prodi;
        this.noTelepon = noTelepon;
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = prodi;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mahasiswa that)) {
            return false;
        }
        return Objects.equals(nim, that.nim);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nim);
    }

    @Override
    public String toString() {
        return "Mahasiswa{nim='" + nim + "', nama='" + nama + "', prodi='" + prodi
                + "', noTelepon='" + noTelepon + "'}";
    }
}
