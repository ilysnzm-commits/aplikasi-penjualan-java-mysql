package penjualan.view;

import penjualan.dao.UserDAO;
import penjualan.exception.InputTidakValidException;
import penjualan.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel CRUD Data User (khusus ADMIN).
 */
public class UserPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Username", "Nama", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JTextField txtNama = new JTextField(15);
    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"ADMIN", "KASIR"});

    private Integer selectedId = null;

    public UserPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Data User", SwingConstants.LEFT), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (Integer) model.getValueAt(row, 0);
                txtUsername.setText((String) model.getValueAt(row, 1));
                txtNama.setText((String) model.getValueAt(row, 2));
                cbRole.setSelectedItem(model.getValueAt(row, 3));
                txtPassword.setText("");
            }
        });

        muatData();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; form.add(txtUsername, gbc);
        gbc.gridx = 2; form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 3; form.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 1; form.add(txtNama, gbc);
        gbc.gridx = 2; form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 3; form.add(cbRole, gbc);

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
            List<User> list = userDAO.getAll();
            for (User u : list) {
                model.addRow(new Object[]{u.getId(), u.getUsername(), u.getNama(), u.getRole()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void validasiForm() throws InputTidakValidException {
        if (txtUsername.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            throw new InputTidakValidException("Username dan Nama wajib diisi");
        }
    }

    private void tambah() {
        try {
            validasiForm();
            if (new String(txtPassword.getPassword()).isEmpty()) {
                throw new InputTidakValidException("Password wajib diisi untuk user baru");
            }
            User user = new User(0, txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()), txtNama.getText().trim(),
                    (String) cbRole.getSelectedItem());
            userDAO.tambah(user);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "User berhasil ditambahkan");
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
            validasiForm();
            String password = new String(txtPassword.getPassword());
            if (password.isEmpty()) {
                // Jika kosong, ambil ulang password lama supaya tidak tertimpa kosong
                User existing = userDAO.getAll().stream()
                        .filter(u -> u.getId() == selectedId)
                        .findFirst().orElseThrow(() -> new InputTidakValidException("Data tidak ditemukan"));
                password = existing.getPassword();
            }
            User user = new User(selectedId, txtUsername.getText().trim(), password,
                    txtNama.getText().trim(), (String) cbRole.getSelectedItem());
            userDAO.update(user);
            muatData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "User berhasil diperbarui");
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
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus user terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            userDAO.hapus(selectedId);
            muatData();
            bersihkanForm();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtUsername.setText("");
        txtPassword.setText("");
        txtNama.setText("");
        cbRole.setSelectedIndex(0);
        table.clearSelection();
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
