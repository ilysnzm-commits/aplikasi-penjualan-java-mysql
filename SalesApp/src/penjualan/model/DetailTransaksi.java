package penjualan.model;

import java.math.BigDecimal;

/**
 * Model satu baris item dalam transaksi penjualan (Barang + Qty).
 */
public class DetailTransaksi {

    private int id;
    private Barang barang;
    private int qty;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailTransaksi() {
    }

    public DetailTransaksi(Barang barang, int qty) {
        this.barang = barang;
        this.qty = qty;
        this.hargaSatuan = barang.getHarga();
        this.subtotal = hargaSatuan.multiply(BigDecimal.valueOf(qty));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Barang getBarang() {
        return barang;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
