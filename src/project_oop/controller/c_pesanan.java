package project_oop.controller;

import project_oop.model.m_pesanan;
import project_oop.view.pesanan;

import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import koneksi.koneksi;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import koneksi.koneksi;
import style_table.ModernTable;

public class c_pesanan {

    private m_pesanan model;
    private pesanan view;

    public c_pesanan() throws SQLException {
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

        this.model = new m_pesanan();
        this.view = new pesanan();
        this.view.setVisible(true);

        this.view.getBtnDaftarGame().addActionListener(new pindahKeDaftarGame());
        this.view.getBtnDashboard().addActionListener(new pindahKeDashboard());
        this.view.getBtnDiskonMingguan().addActionListener(new pindahKeDiskonMingguan());
        this.view.getBtnRiwayatTransaksi().addActionListener(new pindahKeRiwayatTransaksi());

        this.view.getBtnLogout().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object[] options = {"Ya, Keluar", "Batal"};

                int choice = JOptionPane.showOptionDialog(
                        view,
                        "Anda akan diarahkan ke halaman login.\nApakah Anda yakin ingin keluar?",
                        "Konfirmasi Logout",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[1]
                );

                if (choice == 0) {
                    try {
                        new c_user();
                        view.dispose();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(view,
                                "Error: " + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        Logger.getLogger(c_pesanan.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }
        });

        // Listener tombol cari
        this.view.getBtnCari().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanPesanan();
            }
        });

        // Load awal
        tampilkanPesanan();

        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Gagal load FlatLaf: " + ex.getMessage());
        }
    }

    public void tampilkanPesanan() {
        try {
            String search = view.getTxtSearch().getText().trim();
            List<Object[]> dataFromDB = model.getDaftarPesanan(search, 50, 0);

            // Transform data
            List<Object[]> transformedData = new ArrayList<>();
            for (Object[] row : dataFromDB) {
                Object[] newRow = new Object[10];

                // Kolom 0: ID Pesanan (akan di-hide)
                newRow[0] = row[0];

                // Kolom 1: Produk (Nama Game + Token)
                String kategori = row[1] != null ? row[1].toString() : "";
                String namaToken = row[2] != null ? row[2].toString() : "";
                String jumlahToken = row[3] != null ? row[3].toString() : "0";
                newRow[1] = String.format("%s - %s (%s token)", kategori, namaToken, jumlahToken);

                // Kolom 2: Jumlah Beli
                newRow[2] = row[4] != null ? row[4].toString() : "0";

                // Kolom 3: Total Harga
                Object totalHarga = row[5];
                if (totalHarga != null) {
                    newRow[3] = new String[]{totalHarga.toString(), "", ""}; // ✅ Format String[]
                } else {
                    newRow[3] = new String[]{"0", "", ""};
                }

                // Kolom 4: Status
                newRow[4] = row[6] != null ? row[6].toString() : "pending";

                // Kolom 5: Tanggal Pesanan
                newRow[5] = row[7] != null ? row[7].toString() : "";

                // Kolom 6: Nama Pembeli
                newRow[6] = row[8] != null ? row[8].toString() : "";

                // Kolom 7: Aksi
                newRow[7] = "";

                transformedData.add(newRow);
            }

            // Setup & render tabel
            new ModernTable(view.getTblProduk())
                    .setColumns(new String[]{"No", "ID", "Produk", "Jumlah", "Total Harga", "Status", "Tanggal", "Pembeli", "Aksi"})
                    .hideColumn(1) // Hide kolom ID
                    .configureColumn(0, ModernTable.ColumnType.NUMBER, 50)
                    .configureColumn(2, ModernTable.ColumnType.TEXT, 300)
                    .configureColumn(3, ModernTable.ColumnType.NUMBER, 80)
                    .configureColumn(4, ModernTable.ColumnType.PRICE, 150)
                    .configureColumn(5, ModernTable.ColumnType.TEXT, 100)
                    .configureColumn(6, ModernTable.ColumnType.TEXT, 180)
                    .configureColumn(7, ModernTable.ColumnType.TEXT, 150)
                    .configureColumn(8, ModernTable.ColumnType.ACTIONS, 400)
                    .setRowHeight(90)
                    .addActionButton("Berhasil", new Color(34, 139, 34), (row, rowData) -> {
                        String id = rowData[1].toString();
                        updateStatus(id, "berhasil");
                    })
                    .addActionButton("Gagal", new Color(220, 38, 38), (row, rowData) -> {
                        String id = rowData[1].toString();
                        updateStatus(id, "gagal");
                    })
                    .addActionButton("Pending", new Color(251, 146, 60), (row, rowData) -> {
                        String id = rowData[1].toString();
                        updateStatus(id, "pending");
                    })
                    .addActionButton("Hapus", new Color(107, 114, 128), (row, rowData) -> {
                        String id = rowData[1].toString();
                        hapusPesanan(id);
                    })
                    .setData(transformedData)
                    .render();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void updateStatus(String idPesanan, String statusBaru) {
        try {
            int confirm = JOptionPane.showConfirmDialog(view,
                    "Ubah status pesanan menjadi '" + statusBaru.toUpperCase() + "'?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = model.updateStatusPesanan(idPesanan, statusBaru);

                if (success) {
                    // ✅ Jika status berhasil, pindahkan ke transaksi
                    if (statusBaru.equalsIgnoreCase("berhasil")) {
                        pindahKeTransaksi(idPesanan);
                    } else {
                        JOptionPane.showMessageDialog(view, "Status pesanan berhasil diubah!");
                    }

                    tampilkanPesanan(); // Refresh
                } else {
                    JOptionPane.showMessageDialog(view, "Gagal mengubah status pesanan!");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void pindahKeTransaksi(String idPesanan) {
        try {
            koneksi k = new koneksi();

            // ✅ TAMBAHKAN public. prefix
            String sql = "SELECT * FROM public.pindah_pesanan_ke_transaksi(?::uuid)";
            PreparedStatement ps = k.prepareStatement(sql);
            ps.setString(1, idPesanan);

            // ✅ TAMBAHKAN error handling lebih detail
            System.out.println("🔍 DEBUG: Calling pindah_pesanan_ke_transaksi with ID: " + idPesanan);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                boolean success = rs.getBoolean("success");
                String message = rs.getString("message");
                String kodeTransaksi = rs.getString("kode_transaksi");

                System.out.println("🔍 DEBUG: Success = " + success);
                System.out.println("🔍 DEBUG: Message = " + message);
                System.out.println("🔍 DEBUG: Kode Transaksi = " + kodeTransaksi);

                if (success) {
                    JOptionPane.showMessageDialog(view,
                            "✓ Pesanan berhasil dipindahkan ke Transaksi!\n\n"
                            + "Kode Transaksi: " + kodeTransaksi + "\n\n"
                            + "Pesanan telah dihapus dari daftar pesanan.",
                            "Transaksi Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // ✅ TAMPILKAN MESSAGE ERROR DARI FUNCTION
                    JOptionPane.showMessageDialog(view,
                            "❌ Gagal memindahkan pesanan!\n\n" + message,
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else {
                System.err.println("❌ ResultSet kosong!");
                JOptionPane.showMessageDialog(view,
                        "Tidak ada hasil dari function!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

            rs.close();
            ps.close();
            k.close();

        } catch (SQLException ex) {
            System.err.println("❌ SQL ERROR: " + ex.getMessage());
            ex.printStackTrace();

            JOptionPane.showMessageDialog(view,
                    "Error SQL:\n" + ex.getMessage() + "\n\nCek console untuk detail!",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusPesanan(String idPesanan) {
        try {
            int confirm = JOptionPane.showConfirmDialog(view,
                    "Yakin ingin menghapus pesanan ini?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                model.hapusPesanan(idPesanan);
                JOptionPane.showMessageDialog(view, "Pesanan berhasil dihapus!");
                tampilkanPesanan(); // Refresh
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private class pindahKeDaftarGame implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_daftar_game();
                view.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Daftar Game: " + ex.getMessage(),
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
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Daftar Game: " + ex.getMessage(),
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
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Daftar Game: " + ex.getMessage(),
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
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
