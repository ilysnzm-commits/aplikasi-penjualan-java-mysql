package penjualan.view;

import penjualan.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Frame utama (dashboard) setelah login berhasil.
 * Memakai CardLayout untuk berpindah antar-panel fitur (Barang, Pelanggan, dst.)
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);
    private final User loggedInUser;

    public MainFrame(User loggedInUser) {
        this.loggedInUser = loggedInUser;

        setTitle("Aplikasi Penjualan - Login sebagai " + loggedInUser.getNama() + " (" + loggedInUser.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        // ---- Menu sidebar ----
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(0, 1, 0, 4));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBackground(new Color(45, 52, 71));

        addMenuButton(sidebar, "Data Barang", "BARANG");
        addMenuButton(sidebar, "Data Pelanggan", "PELANGGAN");
        addMenuButton(sidebar, "Transaksi Penjualan", "TRANSAKSI");
        addMenuButton(sidebar, "Laporan Penjualan", "LAPORAN");
        if (loggedInUser.isAdmin()) {
            addMenuButton(sidebar, "Data User", "USER");
        }

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(btnLogout);

        // ---- Panel konten (CardLayout) ----
        mainPanel.add(new BarangPanel(), "BARANG");
        mainPanel.add(new PelangganPanel(), "PELANGGAN");
        mainPanel.add(new TransaksiPanel(loggedInUser), "TRANSAKSI");
        mainPanel.add(new LaporanPanel(), "LAPORAN");
        if (loggedInUser.isAdmin()) {
            mainPanel.add(new UserPanel(), "USER");
        }

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        cardLayout.show(mainPanel, "BARANG");
    }

    private void addMenuButton(JPanel sidebar, String label, String cardName) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> cardLayout.show(mainPanel, cardName));
        sidebar.add(btn);
    }
}
