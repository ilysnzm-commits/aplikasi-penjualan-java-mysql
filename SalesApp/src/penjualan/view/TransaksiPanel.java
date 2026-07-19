package penjualan.view;

import penjualan.dao.BarangDAO;
import penjualan.dao.PelangganDAO;
import penjualan.dao.TransaksiDAO;
import penjualan.exception.InputTidakValidException;
import penjualan.exception.StokTidakCukupException;
import penjualan.model.Barang;
import penjualan.model.DetailTransaksi;
import penjualan.model.Pelanggan;
import penjualan.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel Transaksi Penjualan: pilih pelanggan, tambahkan barang ke keranjang,
 * lalu simpan. Penyimpanan memanggil TransaksiDAO yang menggunakan
 * STORED PROCEDURE + TRIGGER + FUNCTION di sisi database.
 */
public class TransaksiPanel extends JPanel {

    private final User kasir;
    private final BarangDAO barangDAO = new BarangDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Barang> cbBarang = new JComboBox<>();
    private final JTextField txtQty = new JTextField(5);

    private final DefaultTableModel keranjangModel = new DefaultTableModel(
            new Object[]{"Barang", "Harga Satuan", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable tblKeranjang = new JTable(keranjangModel);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    private final List<DetailTransaksi> keranjang = new ArrayList<>();

    public TransaksiPanel(User kasir) {
        this.kasir = kasir;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopForm(), BorderLayout.NORTH);
        add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        muatComboBox();
    }

    private JPanel buildTopForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Pelanggan:"), gbc);
        gbc.gridx = 1; panel.add(cbPelanggan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Barang:"), gbc);
        gbc.gridx = 1; panel.add(cbBarang, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Qty:"), gbc);
        gbc.gridx = 3; panel.add(txtQty, gbc);

        JButton btnTambahItem = new JButton("Tambah ke Keranjang");
        gbc.gridx = 4; panel.add(btnTambahItem, gbc);
        btnTambahItem.addActionListener(e -> tambahKeKeranjang());

        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(lblTotal, BorderLayout.WEST);

        JPanel btnPanel = new JPanel();
        JButton btnHapusItem = new JButton("Hapus Item Terpilih");
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnBatal = new JButton("Batal / Kosongkan");
        btnPanel.add(btnHapusItem);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnBatal);
        panel.add(btnPanel, BorderLayout.EAST);

        btnHapusItem.addActionListener(e -> hapusItemTerpilih());
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBatal.addActionListener(e -> kosongkanKeranjang());

        return panel;
    }

    private void muatComboBox() {
        try {
            cbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDAO.getAll()) {
                cbPelanggan.addItem(p);
            }
            cbBarang.removeAllItems();
            for (Barang b : barangDAO.getAll()) {
                cbBarang.addItem(b);
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void tambahKeKeranjang() {
        try {
            Barang barangDipilih = (Barang) cbBarang.getSelectedItem();
            if (barangDipilih == null) {
                throw new InputTidakValidException("Pilih barang terlebih dahulu");
            }
            int qty;
            try {
                qty = Integer.parseInt(txtQty.getText().trim());
            } catch (NumberFormatException ex) {
                throw new InputTidakValidException("Qty harus berupa bilangan bulat");
            }
            if (qty <= 0) {
                throw new InputTidakValidException("Qty harus lebih dari 0");
            }
            if (qty > barangDipilih.getStok()) {
                throw new StokTidakCukupException("Stok " + barangDipilih.getNamaBarang() +
                        " hanya tersedia " + barangDipilih.getStok());
            }

            DetailTransaksi detail = new DetailTransaksi(barangDipilih, qty);
            keranjang.add(detail);
            keranjangModel.addRow(new Object[]{
                    barangDipilih.getNamaBarang(),
                    detail.getHargaSatuan(),
                    qty,
                    detail.getSubtotal()
            });
            hitungUlangTotal();
            txtQty.setText("");
        } catch (InputTidakValidException | StokTidakCukupException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tidak Bisa Menambahkan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusItemTerpilih() {
        int row = tblKeranjang.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item pada keranjang terlebih dahulu");
            return;
        }
        keranjang.remove(row);
        keranjangModel.removeRow(row);
        hitungUlangTotal();
    }

    private void hitungUlangTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailTransaksi d : keranjang) {
            total = total.add(d.getSubtotal());
        }
        lblTotal.setText("Total: Rp " + total);
    }

    private void simpanTransaksi() {
        Pelanggan pelanggan = (Pelanggan) cbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan terlebih dahulu");
            return;
        }
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong");
            return;
        }
        try {
            int idTransaksi = transaksiDAO.simpanTransaksi(pelanggan.getId(), kasir.getId(), keranjang);
            JOptionPane.showMessageDialog(this, "Transaksi #" + idTransaksi + " berhasil disimpan");
            kosongkanKeranjang();
            muatComboBox(); // refresh stok barang setelah trigger mengurangi stok
        } catch (StokTidakCukupException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stok Tidak Cukup", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void kosongkanKeranjang() {
        keranjang.clear();
        keranjangModel.setRowCount(0);
        hitungUlangTotal();
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
