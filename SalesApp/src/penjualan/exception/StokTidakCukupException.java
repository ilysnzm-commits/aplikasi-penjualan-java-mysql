package penjualan.exception;

/**
 * Exception ini dilempar ketika stok barang tidak mencukupi
 * untuk memenuhi jumlah (qty) yang diminta pada transaksi penjualan.
 */
public class StokTidakCukupException extends Exception {
    public StokTidakCukupException(String message) {
        super(message);
    }
}
