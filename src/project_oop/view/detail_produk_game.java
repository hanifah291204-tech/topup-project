/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.view;

import javax.swing.*;
import java.awt.*;

public class detail_produk_game extends JFrame {
    
    private JTable tblProduk;
    private JScrollPane scrollPane;
    private JLabel lblJudulGame;
    private JButton btnKembali;
    
    public detail_produk_game() {
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Detail Produk Game");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Panel Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        panelHeader.setBackground(new Color(59, 130, 246));
        
        lblJudulGame = new JLabel("Pilih Produk");
        lblJudulGame.setFont(new Font("Arial", Font.BOLD, 24));
        lblJudulGame.setForeground(Color.WHITE);
        
        btnKembali = new JButton("← Kembali");
        btnKembali.setBackground(new Color(255, 255, 255, 50));
        btnKembali.setForeground(Color.WHITE);
        btnKembali.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnKembali.setFocusPainted(false);
        btnKembali.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        panelHeader.add(lblJudulGame, BorderLayout.WEST);
        panelHeader.add(btnKembali, BorderLayout.EAST);
        
        add(panelHeader, BorderLayout.NORTH);
        
        // Panel Tabel
        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        tblProduk = new JTable();
        scrollPane = new JScrollPane(tblProduk);
        panelTabel.add(scrollPane, BorderLayout.CENTER);
        
        add(panelTabel, BorderLayout.CENTER);
    }
    
    // Getters
    public JTable getTblProduk() {
        return tblProduk;
    }
    
    public JLabel getLblJudulGame() {
        return lblJudulGame;
    }
    
    public JButton getBtnKembali() {
        return btnKembali;
    }
}