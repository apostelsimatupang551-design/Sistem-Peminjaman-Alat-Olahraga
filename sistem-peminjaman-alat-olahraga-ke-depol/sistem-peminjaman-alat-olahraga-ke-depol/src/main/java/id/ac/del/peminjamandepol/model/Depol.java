package id.ac.del.peminjamandepol.model;

import java.util.Objects;

/**
 * Entitas Depol (Departemen Olahraga) sebagai satu-satunya pihak penyetuju (Single Approver).
 */
public class Depol {

    private final String idDepol;
    private String namaPetugas;
    private String jabatan;
    private String kontakDepol;

    public Depol(String idDepol, String namaPetugas, String jabatan, String kontakDepol) {
        this.idDepol = idDepol;
        this.namaPetugas = namaPetugas;
        this.jabatan = jabatan;
        this.kontakDepol = kontakDepol;
    }

    public String getIdDepol() {
        return idDepol;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }

    public String getKontakDepol() {
        return kontakDepol;
    }

    public void setKontakDepol(String kontakDepol) {
        this.kontakDepol = kontakDepol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Depol that)) {
            return false;
        }
        return Objects.equals(idDepol, that.idDepol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDepol);
    }

    @Override
    public String toString() {
        return "Depol{idDepol='" + idDepol + "', namaPetugas='" + namaPetugas
                + "', jabatan='" + jabatan + "', kontakDepol='" + kontakDepol + "'}";
    }
}
