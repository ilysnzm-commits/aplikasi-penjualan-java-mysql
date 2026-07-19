package penjualan.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk membuka koneksi ke database MySQL memakai JDBC.
 * Sesuaikan URL, USER, dan PASSWORD dengan konfigurasi MySQL Anda.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/db_penjualan?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // isi sesuai password MySQL Anda

    // Cegah instansiasi (utility class)
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Pastikan mysql-connector-j ada di classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
