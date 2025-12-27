/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.controller;

import project_oop.model.m_produk;
import project_oop.view.detail_produk_game;
import style_table.ModernTable;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.formdev.flatlaf.FlatLightLaf;
import project_oop.view.form_beli_dan_bayar;
import session_user.user_session;
import project_oop.view.form_produk_dialog;


public class c_detail_produk_game {
    
    private m_produk model;
    private detail_produk_game view;
    private String idKategoriGame;
    private String namaGame;
    
    public c_detail_produk_game(String idKategoriGame, String namaGame) throws SQLException {
        this.idKategoriGame = idKategoriGame;
        this.namaGame = namaGame;
        
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("FlatLaf gagal di-load: " + e.getMessage());
        }
        
        this.model = new m_produk();
        this.view = new detail_produk_game();
        
        // Set judul game
        this.view.getLblJudulGame().setText(namaGame);
        
        // Button kembali
        this.view.getBtnKembali().addActionListener(e -> {
            view.dispose();
        });
        
        // Load produk
        tampilkanProduk();
        
        this.view.setVisible(true);
    }
    
    private void tampilkanProduk() {
    try {
        List<Object[]> dataFromDB = model.getProdukByKategori(idKategoriGame);
        
        // Transform data
        List<Object[]> transformedData = new ArrayList<>();
        for (Object[] row : dataFromDB) {
            Object[] newRow = new Object[7];
            
            // Kolom 0: ID Produk (hidden)
            newRow[0] = row[0];
            
            // Kolom 1: Nama Token
            newRow[1] = row[1] != null ? row[1].toString() : "";
            
            // Kolom 2: Jumlah Token
            newRow[2] = row[2] != null ? row[2].toString() : "0";
            
            // Kolom 3: Harga
            newRow[3] = row[3] != null ? row[3].toString() : "0";
            
            // Kolom 4: Diskon
            newRow[4] = row[4] != null ? row[4].toString() : "0";
            
            // Kolom 5: Stok
            newRow[5] = row[5] != null ? row[5].toString() : "0";
            
            // Kolom 6: Aksi
            newRow[6] = "";
            
            transformedData.add(newRow);
        }
        
        // Konfigurasi tabel
        ModernTable table = new ModernTable(view.getTblProduk())
            .setColumns(new String[]{"No", "ID", "Jenis Token", "Jumlah Token", "Harga", "Diskon (%)", "Stok", "Aksi"})
            .hideColumn(1) // Hide ID
            .configureColumn(0, ModernTable.ColumnType.NUMBER, 50)
            .configureColumn(2, ModernTable.ColumnType.TEXT, 200)
            .configureColumn(3, ModernTable.ColumnType.NUMBER, 150)
            .configureColumn(4, ModernTable.ColumnType.PRICE, 150)
            .configureColumn(5, ModernTable.ColumnType.NUMBER, 100)
            .configureColumn(6, ModernTable.ColumnType.STOCK, 100)
            .configureColumn(7, ModernTable.ColumnType.ACTIONS, 250) // Ubah lebar kolom aksi
            .setRowHeight(80);
        
        // Tombol Beli (untuk semua user)
        table.addActionButton("Beli Sekarang", new Color(34, 139, 34), (row, rowData) -> {
            String idProduk = rowData[1].toString();
            String namaToken = rowData[2].toString();
            int jumlahToken = Integer.parseInt(rowData[3].toString());
            int harga = Integer.parseInt(rowData[4].toString());
            int stok = Integer.parseInt(rowData[6].toString());
            
            beliProduk(idProduk, namaToken, jumlahToken, harga, stok);
        });
        
        // Tombol Edit (HANYA UNTUK ADMIN)
        if (user_session.isAdmin()) {
            table.addActionButton("Edit", new Color(30, 144, 255), (row, rowData) -> {
                String idProduk = rowData[1].toString();
                editProduk(idProduk);
            });
        }
        
        // Tombol Hapus (HANYA UNTUK ADMIN)
        if (user_session.isAdmin()) {
            table.addActionButton("Hapus", new Color(220, 53, 69), (row, rowData) -> {
                String idProduk = rowData[1].toString();
                String namaToken = rowData[2].toString();
                hapusProduk(idProduk, namaToken);
            });
        }
        
        // Render tabel
        table.setData(transformedData).render();
        
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(view, 
            "Error loading produk: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}
    
    private void beliProduk(String idProduk, String namaToken, int jumlahToken, int harga, int stok) {
        form_beli_dan_bayar dialog = new form_beli_dan_bayar(
            (Frame) SwingUtilities.getWindowAncestor(view),
            idProduk,
            namaGame + " - " + namaToken + " (" + jumlahToken + " token)",
            harga,
            stok
        );
        dialog.setVisible(true);
        
        if (dialog.isPembayaranBerhasil()) {
            JOptionPane.showMessageDialog(view,
                "Pembelian berhasil!\nPesanan Anda sedang diproses.",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE);
            tampilkanProduk(); // Refresh
        }
    }
    private void editProduk(String idProduk) {
    try {
        // Ambil data produk berdasarkan ID
        Object[] produkData = model.getProdukById(idProduk);
        
        if (produkData == null) {
            JOptionPane.showMessageDialog(view,
                "Produk tidak ditemukan!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Buka dialog edit produk
        form_produk_dialog dialog = new form_produk_dialog(
            (Frame) SwingUtilities.getWindowAncestor(view),
            "Edit Produk",
            idProduk,
            produkData
        );
        dialog.setVisible(true);
        
        // Refresh tabel setelah edit
        if (dialog.isDataChanged()) {
            tampilkanProduk();
            JOptionPane.showMessageDialog(view,
                "Produk berhasil diupdate!",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE);
        }
        
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(view,
            "Error saat mengedit produk: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}
    private void hapusProduk(String idProduk, String namaToken) {
    // Konfirmasi hapus
    int confirm = JOptionPane.showConfirmDialog(view,
        "Apakah Anda yakin ingin menghapus produk:\n" + namaToken + "?",
        "Konfirmasi Hapus",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);
    
    if (confirm == JOptionPane.YES_OPTION) {
        try {
            // Hapus produk dari database
            boolean success = model.hapusProduk(idProduk);
            
            if (success) {
                JOptionPane.showMessageDialog(view,
                    "Produk berhasil dihapus!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh tabel
                tampilkanProduk();
            } else {
                JOptionPane.showMessageDialog(view,
                    "Gagal menghapus produk!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view,
                "Error saat menghapus produk: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
}