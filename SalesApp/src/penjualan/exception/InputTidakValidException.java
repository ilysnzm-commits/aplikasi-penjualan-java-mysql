package penjualan.exception;

/**
 * Exception ini dilempar ketika input dari form GUI tidak valid,
 * misalnya field kosong, harga negatif, atau format angka salah.
 */
public class InputTidakValidException extends Exception {
    public InputTidakValidException(String message) {
        super(message);
    }
}
