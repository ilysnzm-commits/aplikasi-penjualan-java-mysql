package penjualan.dao;

import penjualan.exception.StokTidakCukupException;
import penjualan.model.DetailTransaksi;
import penjualan.model.Transaksi;
import penjualan.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk transaksi penjualan.
 * Memanfaatkan STORED PROCEDURE (sp_buat_transaksi, sp_tambah_item_transaksi)
 * yang sudah dibuat di database, termasuk TRIGGER cek stok & update stok,
 * serta FUNCTION penghitung total yang berjalan otomatis di sisi database.
 */
public class TransaksiDAO {

    /**
     * Menyimpan sebuah transaksi lengkap beserta seluruh item detailnya
     * dalam satu unit kerja (transaction) JDBC.
     *
     * @return id_transaksi yang baru dibuat
     */
    public int simpanTransaksi(int idPelanggan, int idUser, List<DetailTransaksi> items)
            throws SQLException, StokTidakCukupException {

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idTransaksi;
            // 1) Panggil stored procedure untuk membuat header transaksi
            try (CallableStatement cs = conn.prepareCall("{call sp_buat_transaksi(?, ?, ?)}")) {
                cs.setInt(1, idPelanggan);
                cs.setInt(2, idUser);
                cs.registerOutParameter(3, Types.INTEGER);
                cs.execute();
                idTransaksi = cs.getInt(3);
            }

            // 2) Panggil stored procedure untuk setiap item barang
            //    (trigger di database otomatis mengecek & mengurangi stok)
            try (CallableStatement cs = conn.prepareCall("{call sp_tambah_item_transaksi(?, ?, ?)}")) {
                for (DetailTransaksi item : items) {
                    cs.setInt(1, idTransaksi);
                    cs.setInt(2, item.getBarang().getId());
                    cs.setInt(3, item.getQty());
                    cs.execute();
                }
            }

            conn.commit();
            return idTransaksi;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            // Trigger trg_cek_stok melempar SQLSTATE 45000 dengan pesan stok tidak cukup
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("stok")) {
                throw new StokTidakCukupException(e.getMessage());
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /** Mengambil data laporan penjualan dari VIEW view_laporan_penjualan. */
    public List<Object[]> getLaporanPenjualan() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id_transaksi, tanggal, nama_pelanggan, nama_kasir, total FROM view_laporan_penjualan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("id_transaksi"),
                        rs.getTimestamp("tanggal"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_kasir"),
                        rs.getBigDecimal("total")
                });
            }
        }
        return rows;
    }

    /** Total keseluruhan penjualan (dipakai untuk ringkasan laporan). */
    public BigDecimal getTotalKeseluruhan() throws SQLException {
        String sql = "SELECT IFNULL(SUM(total), 0) AS grand_total FROM view_laporan_penjualan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getBigDecimal("grand_total");
            }
        }
        return BigDecimal.ZERO;
    }
}
