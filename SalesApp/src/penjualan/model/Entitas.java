package penjualan.model;

/**
 * Kelas abstrak sebagai induk (superclass) dari entitas yang punya
 * identitas berupa "orang", yaitu User dan Pelanggan.
 * Mendemonstrasikan konsep INHERITANCE dan POLIMORFISME
 * (lewat method abstrak getInfo() yang di-override berbeda-beda oleh subclass).
 */
public abstract class Entitas {

    // ENKAPSULASI: field private/protected, hanya bisa diakses lewat getter/setter
    protected int id;
    protected String nama;

    public Entitas() {
    }

    public Entitas(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    /**
     * Method abstrak: setiap subclass WAJIB menyediakan implementasinya sendiri.
     * Inilah inti dari POLIMORFISME: pemanggilan getInfo() akan menghasilkan
     * output berbeda tergantung objek aktualnya (User atau Pelanggan).
     */
    public abstract String getInfo();
}
