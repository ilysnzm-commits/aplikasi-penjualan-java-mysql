package penjualan.model;

/**
 * Model data Pelanggan.
 * Mewarisi (extends) Entitas -> contoh INHERITANCE yang lain, sejajar dengan User.
 */
public class Pelanggan extends Entitas {

    private String alamat;
    private String telepon;

    public Pelanggan() {
        super();
    }

    public Pelanggan(int id, String nama, String alamat, String telepon) {
        super(id, nama);
        this.alamat = alamat;
        this.telepon = telepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    // POLIMORFISME: implementasi getInfo() versi Pelanggan (berbeda dari User)
    @Override
    public String getInfo() {
        return "Pelanggan #" + id + " - " + nama + " - " + alamat + " - " + telepon;
    }

    @Override
    public String toString() {
        return nama;
    }
}
