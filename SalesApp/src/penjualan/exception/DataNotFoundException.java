package penjualan.exception;

/**
 * Exception ini dilempar ketika data yang dicari (barang, pelanggan, user, dll)
 * tidak ditemukan di database.
 */
public class DataNotFoundException extends Exception {
    public DataNotFoundException(String message) {
        super(message);
    }
}
