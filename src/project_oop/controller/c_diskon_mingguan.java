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
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import project_oop.model.m_diskon_mingguan;
import project_oop.view.diskon_mingguan;

/**
 *
 * @author MyBook Z Series
 */
public class c_diskon_mingguan {

    private m_diskon_mingguan model;
    private diskon_mingguan view;

    public c_diskon_mingguan() throws SQLException {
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

        this.model = new m_diskon_mingguan();
        this.view = new diskon_mingguan();
        this.view.setVisible(true);
        
        this.view.getBtnDaftarGame().addActionListener(new pindahKeDaftargame());
        this.view.getBtnPesanan().addActionListener(new pindahKePesanan());
        this.view.getBtnRiwayatTransaksi().addActionListener(new pindahKeRiwayatTransaksi());
        this.view.getBtnDashboard().addActionListener(new pindahKeDashboard());
    }
    
    private class pindahKeDaftargame implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_daftar_game();
                view.dispose();
                System.out.println("Navigasi Ke Halaman Pesanan");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Pesanan: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }

    }
    
    private class pindahKePesanan implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_pesanan();
                view.dispose();
                System.out.println("Navigasi Ke Halaman Pesanan");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Pesanan: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }

    }
    
    private class pindahKeRiwayatTransaksi implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_riwayat_transaksi();
                view.dispose();
                System.out.println("Navigasi Ke Halaman Pesanan");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Pesanan: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }

    }
    
    private class pindahKeDashboard implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_dashboard();
                view.dispose();
                System.out.println("Navigasi Ke Halaman Pesanan");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Pesanan: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }

    }
}


