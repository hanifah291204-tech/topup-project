/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import project_oop.model.m_riwayat_transaksi;
import project_oop.view.riwayat_transaksi;
import style_table.ModernTable;

/**
 *
 * @author MyBook Z Series
 */
public class c_riwayat_transaksi {

    private m_riwayat_transaksi model;
    private riwayat_transaksi view;

    public c_riwayat_transaksi() throws SQLException {

        this.model = new m_riwayat_transaksi();
        this.view = new riwayat_transaksi();
        this.view.setVisible(true);

        this.view.getBtnDaftarGame().addActionListener(new pindahKeDaftargame());
        this.view.getBtnPesanan().addActionListener(new pindahKePesanan());
        this.view.getBtnDiskonMingguan().addActionListener(new pindahKeDiskonMingguan());
        this.view.getBtnDashboard().addActionListener(new pindahKeDashboard());

        this.view.getBtnCari().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanRiwayat();
            }
        });

        tampilkanRiwayat();
    }

    public void tampilkanRiwayat() {
        try {
            String search = ""; // Atau ambil dari txtSearch jika ada
            List<Object[]> dataFromDB = model.getRiwayatTransaksi(search, 100, 0);

            List<Object[]> transformedData = new ArrayList<>();
            for (Object[] row : dataFromDB) {
                Object[] newRow = new Object[12];

// 0 = No (auto oleh ModernTable)
                newRow[1] = row[1]; // Kode Transaksi

                String kategori = row[2] != null ? row[2].toString() : "-";
                String namaToken = row[3] != null ? row[3].toString() : "-";
                String jumlahToken = row[4] != null ? row[4].toString() : "0";
                newRow[2] = kategori + " - " + namaToken + " (" + jumlahToken + " token)";

                newRow[3] = row[5]; // Jumlah Beli

                Object totalHarga = row[6];
                newRow[4] = new String[]{totalHarga != null ? totalHarga.toString() : "0", "", ""};

                newRow[5] = row[7]; // ID Game
                newRow[6] = row[8]; // Server
                newRow[7] = row[9]; // Metode
                newRow[8] = row[10]; // Status
                newRow[9] = row[11]; // Tanggal
                newRow[10] = row[12]; // Pembeli

                transformedData.add(newRow);
            }

            new ModernTable(view.getTableRiwayatTransaksi())
                    .setColumns(new String[]{"No", "ID", "Kode Transaksi", "Produk", "Jumlah", "Total",
                "ID Game", "Server", "Metode", "Status", "Tanggal", "Pembeli"})
                    .hideColumn(1) // Hide ID
                    .configureColumn(0, ModernTable.ColumnType.NUMBER, 50)
                    .configureColumn(2, ModernTable.ColumnType.TEXT, 120) // Kode Transaksi
                    .configureColumn(3, ModernTable.ColumnType.TEXT, 250)
                    .configureColumn(4, ModernTable.ColumnType.NUMBER, 80)
                    .configureColumn(5, ModernTable.ColumnType.PRICE, 120)
                    .configureColumn(6, ModernTable.ColumnType.TEXT, 100)
                    .configureColumn(7, ModernTable.ColumnType.TEXT, 80)
                    .configureColumn(8, ModernTable.ColumnType.TEXT, 100)
                    .configureColumn(9, ModernTable.ColumnType.TEXT, 100)
                    .configureColumn(10, ModernTable.ColumnType.TEXT, 150)
                    .configureColumn(11, ModernTable.ColumnType.TEXT, 120)
                    .setRowHeight(80)
                    .setData(transformedData)
                    .render();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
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

    private class pindahKeDiskonMingguan implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_diskon_mingguan();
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
