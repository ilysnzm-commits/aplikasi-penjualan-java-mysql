package penjualan.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model header Transaksi Penjualan.
 * Memiliki relasi ke Pelanggan, User (kasir), dan daftar DetailTransaksi.
 */
public class Transaksi {

    private int id;
    private Timestamp tanggal;
    private Pelanggan pelanggan;
    private User kasir;
    private BigDecimal total = BigDecimal.ZERO;
    private final List<DetailTransaksi> detailList = new ArrayList<>();

    public Transaksi() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Timestamp getTanggal() {
        return tanggal;
    }

    public void setTanggal(Timestamp tanggal) {
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public User getKasir() {
        return kasir;
    }

    public void setKasir(User kasir) {
        this.kasir = kasir;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetailTransaksi> getDetailList() {
        return detailList;
    }

    public void tambahDetail(DetailTransaksi detail) {
        detailList.add(detail);
    }
}
