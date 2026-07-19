package penjualan.view;

import penjualan.dao.BarangDAO;
import penjualan.exception.InputTidakValidException;
import penjualan.model.Barang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel CRUD Data Barang + Pencarian Data Barang.
 */
public class BarangPanel extends JPanel {

    private final BarangDAO barangDAO = new BarangDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Barang", "Kategori", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtKategori = new JTextField(12);
    private final JTextField txtHarga = new JTextField(10);
    private final JTextField txtStok = new JTextField(6);
    private final JTextField txtCari = new JTextField(18);

    private Integer selectedId = null;

    public BarangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (Integer) model.getValueAt(row, 0);
                txtKode.setText((String) model.getValueAt(row, 1));
                txtNama.setText((String) model.getValueAt(row, 2));
                txtKategori.setText((String) model.getValueAt(row, 3));
                txtHarga.setText(model.getValueAt(row, 4).toString());
                txtStok.setText(model.getValueAt(row, 5).toString());
            }
        });

        muatData();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Data Barang"), BorderLayout.WEST);

        JPanel searchPanel = new JPanel();
        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Tampilkan Semua");
        searchPanel.add(new JLabel("Cari (kode/nama):"));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        top.add(searchPanel, BorderLayout.EAST);

        btnCari.addActionListener(e -> cari());
        btnReset.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> cari());

        return top;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Kode:"), gbc);
        gbc.gridx = 1; form.add(txtKode, gbc);
        gbc.gridx = 2; form.add(new JLabel("Nama Barang:"), gbc);
        gbc.gridx = 3; form.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1; form.add(txtKategori, gbc);
        gbc.gridx = 2; form.add(new JLabel("Harga:"), gbc);
        gbc.gridx = 3; form.add(txtHarga, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Stok:"), gbc);
        gbc.gridx = 1; form.add(txtStok, gbc);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnTambah);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnBersih);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        form.add(btnPanel, gbc);

        btnTambah.addActionListener(e -> tambah());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkanForm());

        return form;
    }

    private void muatData() {
        try {
            model.setRowCount(0);
            List<Barang> list = barangDAO.getAll();
            for (Barang b : list) {
                model.addRow(new Object[]{b.getId(), b.getKodeBarang(), b.getNamaBarang(), b.getKategori(), b.getHarga(), b.getStok()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void cari() {
        try {
            model.setRowCount(0);
            List<Barang> list = barangDAO.cari(txtCari.getText().trim());
            for (Barang b : list) {
                model.addRow(new Object[]{b.getId(), b.getKodeBarang(), b.getNamaBarang(), b.getKategori(), b.getHarga(), b.getStok()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private Barang bacaForm(int id) throws InputTidakValidException {
        if (txtKode.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            throw new InputTidakValidException("Kode dan Nama Barang wajib diisi");
        }
        BigDecimal harga;
        int stok;
        try {
            harga = new BigDecimal(txtHarga.getText().trim());
        } catch (NumberFormatException ex) {
            throw new InputTidakValidException("Harga harus berupa angka");
        }
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            throw new InputTidakValidException("Stok harus berupa bilangan bulat");
        }
        try {
            return new Barang(id, txtKode.getText().trim(), txtNama.getText().trim(),
                    txtKategori.getText().trim(), harga, stok);
        } catch (IllegalArgumentException ex) {
            // ditangkap dari validasi setter di model Barang (enkapsulasi)
            throw new InputTidakValidException(ex.getMessage());
        }
    }

    private void tambah() {
        try {
            Barang b = bacaForm(0);
            barangDAO.tambah(b);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan");
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void update() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        try {
            Barang b = bacaForm(selectedId);
            barangDAO.update(b);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Barang berhasil diperbarui");
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void hapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus barang terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            barangDAO.hapus(selectedId);
            muatData();
            bersihkanForm();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtKode.setText("");
        txtNama.setText("");
        txtKategori.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
