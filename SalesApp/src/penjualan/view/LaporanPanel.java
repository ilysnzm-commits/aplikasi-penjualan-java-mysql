package penjualan.view;

import penjualan.dao.TransaksiDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel Laporan Penjualan.
 * Datanya diambil langsung dari VIEW view_laporan_penjualan di database.
 */
public class LaporanPanel extends JPanel {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID Transaksi", "Tanggal", "Pelanggan", "Kasir", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel lblGrandTotal = new JLabel("Grand Total: Rp 0");

    public LaporanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Laporan Penjualan"), BorderLayout.WEST);
        JButton btnRefresh = new JButton("Refresh");
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(lblGrandTotal, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> muatData());
        muatData();
    }

    private void muatData() {
        try {
            model.setRowCount(0);
            List<Object[]> rows = transaksiDAO.getLaporanPenjualan();
            for (Object[] row : rows) {
                model.addRow(row);
            }
            BigDecimal grandTotal = transaksiDAO.getTotalKeseluruhan();
            lblGrandTotal.setText("Grand Total: Rp " + grandTotal);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
