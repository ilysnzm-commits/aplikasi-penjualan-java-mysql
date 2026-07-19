package penjualan;

import penjualan.view.LoginFrame;

import javax.swing.*;

/**
 * Titik masuk (entry point) Aplikasi Penjualan Berbasis Java GUI dan MySQL.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Jika gagal, gunakan look and feel default
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
