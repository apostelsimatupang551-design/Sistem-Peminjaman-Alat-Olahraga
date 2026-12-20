package id.ac.del.peminjamandepol.model;

import java.util.Objects;

/**
 * Entitas AlatOlahraga sebagai data master inventaris olahraga yang dikelola Depol.
 */
public class AlatOlahraga {

    private final String kodeAlat;
    private String namaAlat;
    private String kategori;
    private int stokTersedia;

    public AlatOlahraga(String kodeAlat, String namaAlat, String kategori, int stokTersedia) {
        this.kodeAlat = kodeAlat;
        this.namaAlat = namaAlat;
        this.kategori = kategori;
        this.stokTersedia = stokTersedia;
    }

    public String getKodeAlat() {
        return kodeAlat;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public void setNamaAlat(String namaAlat) {
        this.namaAlat = namaAlat;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    /**
     * Mengurangi stok tersedia saat peminjaman disetujui Depol.
     */
    public void kurangiStok(int jumlah) {
        this.stokTersedia -= jumlah;
    }

    /**
     * Menambahkan stok tersedia kembali saat pengembalian alat diverifikasi Depol.
     */
    public void tambahStok(int jumlah) {
        this.stokTersedia += jumlah;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AlatOlahraga that)) {
            return false;
        }
        return Objects.equals(kodeAlat, that.kodeAlat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeAlat);
    }

    @Override
    public String toString() {
        return "AlatOlahraga{kodeAlat='" + kodeAlat + "', namaAlat='" + namaAlat
                + "', kategori='" + kategori + "', stokTersedia=" + stokTersedia + "}";
    }
}
