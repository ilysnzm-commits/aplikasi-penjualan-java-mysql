package penjualan.dao;

import penjualan.exception.DataNotFoundException;
import penjualan.model.Pelanggan;
import penjualan.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel tb_pelanggan.
 */
public class PelangganDAO {

    public List<Pelanggan> getAll() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_pelanggan ORDER BY id_pelanggan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Pencarian Data Pelanggan berdasarkan nama atau telepon. */
    public List<Pelanggan> cari(String keyword) throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_pelanggan WHERE nama LIKE ? OR telepon LIKE ? ORDER BY id_pelanggan";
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

    public Pelanggan getById(int id) throws SQLException, DataNotFoundException {
        String sql = "SELECT * FROM tb_pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataNotFoundException("Pelanggan dengan id " + id + " tidak ditemukan");
    }

    public void tambah(Pelanggan pelanggan) throws SQLException {
        String sql = "INSERT INTO tb_pelanggan (nama, alamat, telepon) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getAlamat());
            ps.setString(3, pelanggan.getTelepon());
            ps.executeUpdate();
        }
    }

    public void update(Pelanggan pelanggan) throws SQLException {
        String sql = "UPDATE tb_pelanggan SET nama=?, alamat=?, telepon=? WHERE id_pelanggan=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getAlamat());
            ps.setString(3, pelanggan.getTelepon());
            ps.setInt(4, pelanggan.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM tb_pelanggan WHERE id_pelanggan=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama"),
                rs.getString("alamat"),
                rs.getString("telepon")
        );
    }
}
