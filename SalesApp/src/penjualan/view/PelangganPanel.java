package penjualan.view;

import penjualan.dao.PelangganDAO;
import penjualan.exception.InputTidakValidException;
import penjualan.model.Pelanggan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel CRUD Data Pelanggan + Pencarian Data Pelanggan.
 */
public class PelangganPanel extends JPanel {

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama", "Alamat", "Telepon"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtNama = new JTextField(15);
    private final JTextField txtAlamat = new JTextField(20);
    private final JTextField txtTelepon = new JTextField(12);
    private final JTextField txtCari = new JTextField(18);

    private Integer selectedId = null;

    public PelangganPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (Integer) model.getValueAt(row, 0);
                txtNama.setText((String) model.getValueAt(row, 1));
                txtAlamat.setText((String) model.getValueAt(row, 2));
                txtTelepon.setText((String) model.getValueAt(row, 3));
            }
        });

        muatData();
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Data Pelanggan"), BorderLayout.WEST);

        JPanel searchPanel = new JPanel();
        JButton btnCari = new JButton("Cari");
        JButton btnReset = new JButton("Tampilkan Semua");
        searchPanel.add(new JLabel("Cari (nama/telepon):"));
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

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 1; form.add(txtNama, gbc);
        gbc.gridx = 2; form.add(new JLabel("Telepon:"), gbc);
        gbc.gridx = 3; form.add(txtTelepon, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; form.add(txtAlamat, gbc);
        gbc.gridwidth = 1;

        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnTambah);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnBersih);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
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
            List<Pelanggan> list = pelangganDAO.getAll();
            for (Pelanggan p : list) {
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getAlamat(), p.getTelepon()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void cari() {
        try {
            model.setRowCount(0);
            List<Pelanggan> list = pelangganDAO.cari(txtCari.getText().trim());
            for (Pelanggan p : list) {
                model.addRow(new Object[]{p.getId(), p.getNama(), p.getAlamat(), p.getTelepon()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private Pelanggan bacaForm(int id) throws InputTidakValidException {
        if (txtNama.getText().trim().isEmpty()) {
            throw new InputTidakValidException("Nama pelanggan wajib diisi");
        }
        return new Pelanggan(id, txtNama.getText().trim(), txtAlamat.getText().trim(), txtTelepon.getText().trim());
    }

    private void tambah() {
        try {
            Pelanggan p = bacaForm(0);
            pelangganDAO.tambah(p);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil ditambahkan");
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
            Pelanggan p = bacaForm(selectedId);
            pelangganDAO.update(p);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Pelanggan berhasil diperbarui");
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
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus pelanggan terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            pelangganDAO.hapus(selectedId);
            muatData();
            bersihkanForm();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
        table.clearSelection();
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
