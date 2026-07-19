package penjualan.dao;

import penjualan.exception.DataNotFoundException;
import penjualan.model.Barang;
import penjualan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel tb_barang.
 * Menyediakan operasi CRUD dan pencarian barang.
 */
public class BarangDAO {

    public List<Barang> getAll() throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_barang ORDER BY id_barang";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Pencarian Data Barang berdasarkan kode atau nama (LIKE, case-insensitive). */
    public List<Barang> cari(String keyword) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_barang WHERE kode_barang LIKE ? OR nama_barang LIKE ? ORDER BY id_barang";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Barang getById(int id) throws SQLException, DataNotFoundException {
        String sql = "SELECT * FROM tb_barang WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataNotFoundException("Barang dengan id " + id + " tidak ditemukan");
    }

    public void tambah(Barang barang) throws SQLException {
        String sql = "INSERT INTO tb_barang (kode_barang, nama_barang, kategori, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setString(3, barang.getKategori());
            ps.setBigDecimal(4, barang.getHarga());
            ps.setInt(5, barang.getStok());
            ps.executeUpdate();
        }
    }

    public void update(Barang barang) throws SQLException {
        String sql = "UPDATE tb_barang SET kode_barang=?, nama_barang=?, kategori=?, harga=?, stok=? WHERE id_barang=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setString(3, barang.getKategori());
            ps.setBigDecimal(4, barang.getHarga());
            ps.setInt(5, barang.getStok());
            ps.setInt(6, barang.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM tb_barang WHERE id_barang=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getInt("id_barang"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("kategori"),
                rs.getBigDecimal("harga"),
                rs.getInt("stok")
        );
    }
}
