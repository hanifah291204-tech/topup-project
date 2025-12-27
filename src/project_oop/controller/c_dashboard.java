/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.controller;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import project_oop.view.dashboard;
import project_oop.model.m_dashboard;
import project_oop.view.daftar_game;

/**
 *
 * @author MyBook Z Series
 */
public class c_dashboard {

    private m_dashboard model;
    private dashboard view;

    // ✅ CONSTRUCTOR
    public c_dashboard() throws SQLException {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.selectionBackground", new Color(220, 235, 252));
            UIManager.put("Table.selectionForeground", Color.BLACK);
            UIManager.put("Table.alternateRowColor", new Color(250, 250, 250));
        } catch (Exception e) {
            System.err.println("FlatLaf gagal di-load: " + e.getMessage());
        }
        this.model = new m_dashboard();
        this.view = new dashboard();
        this.view.setVisible(true);

        this.view.getBtnDaftarGameDashboard().addActionListener(new pindahKeDaftarGame());

        this.view.getBtnLogOut().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Custom option pane
                Object[] options = {"Ya, Keluar", "Batal"};

                int choice = JOptionPane.showOptionDialog(
                        view,
                        "Anda akan diarahkan ke halaman login.\nApakah Anda yakin ingin keluar?",
                        "Konfirmasi Logout",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[1] // Default button adalah "Batal"
                );

                if (choice == 0) { // Ya, Keluar
                    try {
                        // Clear session jika ada
                        // UserSession.clearSession();

                        // Arahkan ke halaman login
                        new c_user();
                        view.dispose();

                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(view,
                                "Error: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        Logger.getLogger(c_daftar_game.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }

            /**
             * Listener untuk tombol pindah ke halaman Daftar Game
             */
        });

    }

    private class pindahKeDaftarGame implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_daftar_game();
                view.dispose();;
// pindah halaman
            } catch (SQLException ex) {
                System.getLogger(c_dashboard.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }

}
