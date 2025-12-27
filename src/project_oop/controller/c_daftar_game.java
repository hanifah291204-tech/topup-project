package project_oop.controller;

import project_oop.model.m_produk;
import project_oop.view.form_produk_dialog;

import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Frame;
import java.util.logging.Logger;
import java.util.logging.Level;

import java.util.ArrayList;
import style_table.ModernTable;
import project_oop.controller.c_dashboard;
import project_oop.view.daftar_game;
import project_oop.view.pesanan;
import project_oop.view.dashboard;
import koneksi.koneksi;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import session_user.user_session;
import rbac.Permission;
import rbac.UIPermissionHelper;

public class c_daftar_game {

    private m_produk model;
    private daftar_game view;
    private koneksi koneksiDB;

    public c_daftar_game() throws SQLException {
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

        this.model = new m_produk();
        this.view = new daftar_game();
        this.koneksiDB = new koneksi();

        setupPermissions(); // Setup permission untuk buttons

        this.view.setVisible(true);
        this.view.getBtnCari().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanProduk();
            }
        });

        this.view.getBtnpesanan().addActionListener(new pindahKePesanan());
        this.view.getBtnDashboard().addActionListener(new pindahKeDashboard());
        this.view.getBtnDiskonMingguan().addActionListener(new pindahKeDiskonMingguan());
        this.view.getBtnRiwayatTransaksi().addActionListener(new pindahKeRiwayatTransaksi());

        this.view.getBtnTambahProduk().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaTambahProduk();
            }
        });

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
                        user_session.clearSession();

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
        });

        // Load awal
        tampilkanProduk();

        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            Logger.getLogger(c_daftar_game.class.getName())
                    .log(Level.SEVERE, null, ex);
        }

    }

    public void tampilkanProduk() {
        try {
            String search = view.getTxtSearch().getText().trim();

            // ✅ GANTI: Pakai getDaftarKategoriUnik (bukan getDaftarProduk)
            List<Object[]> dataFromDB = model.getDaftarKategoriUnik(search, 50, 0);

            // Transform data
            List<Object[]> transformedData = new ArrayList<>();
            for (Object[] row : dataFromDB) {
                Object[] newRow = new Object[6];

                // Kolom 0: ID Kategori (hidden)
                newRow[0] = row[0];

                // Kolom 1: Nama Game
                newRow[1] = row[1] != null ? row[1].toString() : "";

                // Kolom 2: Total Produk
                newRow[2] = row[2] != null ? row[2].toString() : "0";

                // Kolom 3: Harga Terendah 
                if (row[3] != null) {
                    newRow[3] = new String[]{row[3].toString(), "", ""}; 
                } else {
                    newRow[3] = new String[]{"0", "", ""};
                }

                // Kolom 4: Harga Tertinggi 
                if (row[4] != null) {
                    newRow[4] = new String[]{row[4].toString(), "", ""}; 
                } else {
                    newRow[4] = new String[]{"0", "", ""};
                }

                // Kolom 5: Aksi
                newRow[5] = "";

                transformedData.add(newRow);
            }

            new ModernTable(view.getTblProduk())
                    .setColumns(new String[]{"No", "ID", "Jenis Game", "Total Produk", "Harga Mulai", "Harga Maks", "Aksi"})
                    .hideColumn(1) // Hide kolom ID
                    .configureColumn(0, ModernTable.ColumnType.NUMBER, 50)
                    .configureColumn(2, ModernTable.ColumnType.TEXT, 250)
                    .configureColumn(3, ModernTable.ColumnType.NUMBER, 120)
                    .configureColumn(4, ModernTable.ColumnType.PRICE, 150)
                    .configureColumn(5, ModernTable.ColumnType.PRICE, 150)
                    .configureColumn(6, ModernTable.ColumnType.ACTIONS, 200)
                    .setRowHeight(90)
                    // ✅ GANTI: Hanya 1 button action
                    .addActionButton("Pilih Produk", new Color(59, 130, 246), (row, rowData) -> {
                        String idKategori = rowData[1].toString();
                        String namaGame = rowData[2].toString();
                        bukaDetailProduk(idKategori, namaGame);
                    })
                    .setData(transformedData)
                    .render();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage());
        }
    }

    // Method Ke Detail Produk
    private void bukaDetailProduk(String idKategori, String namaGame) {
        try {
            new c_detail_produk_game(idKategori, namaGame);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view,
                    "Error membuka detail produk: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // Method tambah
    private void bukaTambahProduk() {
        try {
            // Buat instance dialog
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(view);
            form_produk_dialog dialog = new form_produk_dialog(parentFrame);

            // Load data kategori game dan jenis token ke ComboBox
            loadKategoriGame(dialog.getCmbKategori());
            loadJenisToken(dialog.getCmbJenisToken());

            // Tambahkan action listener untuk button Simpan
            dialog.getBtnSimpan().addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    simpanProdukBaru(dialog);
                }
            });

            // Tampilkan dialog
            dialog.setVisible(true);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view,
                    "Error membuka form tambah produk: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // Load Kategori keComboBox
    private void loadKategoriGame(JComboBox<String> comboBox) throws SQLException {
        comboBox.removeAllItems();
        comboBox.addItem("-- Pilih Kategori Game --");

        String sql = "SELECT id_kategori_game, nama_kategori FROM kategori_game ORDER BY nama_kategori";

        try (PreparedStatement ps = koneksiDB.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("id_kategori_game");
                String nama = rs.getString("nama_kategori");
                comboItem item = new comboItem(id, nama);
                comboBox.addItem(item.toString());
            }
        }
    }

    //Load Jenis Token KeComboBox
    private void loadJenisToken(JComboBox<String> comboBox) throws SQLException {
        comboBox.removeAllItems();
        comboBox.addItem("-- Pilih Jenis Token --");

        String sql = "SELECT id_jenis_token, nama_token FROM jenis_token ORDER BY nama_token";

        try (PreparedStatement ps = koneksiDB.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("id_jenis_token");
                String nama = rs.getString("nama_token");
                comboItem item = new comboItem(id, nama);
                comboBox.addItem(item.toString());
            }
        }
    }

    //Method Simpan Produk Langsung KeDatabase
    private void simpanProdukBaru(form_produk_dialog dialog) {
        try {
            //Validasi Input
            if (dialog.getCmbKategori().getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(dialog,
                        "Silakan pilih kategori game!",
                        "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                dialog.getCmbKategori().requestFocus();
                return;
            }

            if (dialog.getCmbJenisToken().getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(dialog,
                        "Silakan pilih jenis token!",
                        "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                dialog.getCmbJenisToken().requestFocus();
                return;
            }

            String hargaStr = dialog.getTxtHarga().getText().trim();
            if (hargaStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Harga tidak boleh kosong!",
                        "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                dialog.getTxtHarga().requestFocus();
                return;
            }

            // ===== PARSE DATA =====
            String kategoriId = getIdFromComboBox(dialog.getCmbKategori(), "kategori_game", "id_kategori_game", "nama_kategori");
            String tokenId = getIdFromComboBox(dialog.getCmbJenisToken(), "jenis_token", "id_jenis_token", "nama_token");
            int harga;
            try {
                harga = Integer.parseInt(hargaStr);
                if (harga <= 0) {
                    throw new NumberFormatException("Harga harus lebih besar dari 0");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Harga harus berupa angka positif!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                dialog.getTxtHarga().requestFocus();
                return;
            }

            int stok = (Integer) dialog.getSpnStok().getValue();
            int jumlahToken = (Integer) dialog.getSpnJumlahToken().getValue();

            if (jumlahToken <= 0) {
                JOptionPane.showMessageDialog(dialog,
                        "Jumlah token harus lebih besar dari 0!",
                        "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                dialog.getSpnJumlahToken().requestFocus();
                return;
            }

            // ===== KONFIRMASI =====
            String namaKategori = (String) dialog.getCmbKategori().getSelectedItem();
            String namaToken = (String) dialog.getCmbJenisToken().getSelectedItem();

            int confirm = JOptionPane.showConfirmDialog(dialog,
                    "Simpan produk baru?\n\n"
                    + "Kategori: " + namaKategori + "\n"
                    + "Jenis Token: " + namaToken + "\n"
                    + "Jumlah Token: " + String.format("%,d", jumlahToken) + "\n"
                    + "Harga: Rp " + String.format("%,d", harga) + "\n"
                    + "Stok: " + String.format("%,d", stok),
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                // ===== SIMPAN KE DATABASE =====
                model.tambahProduk(kategoriId, tokenId, harga, stok, jumlahToken);

                JOptionPane.showMessageDialog(dialog,
                        "✅ Produk berhasil ditambahkan!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);

                dialog.dispose();

                // Refresh tabel
                tampilkanProduk();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(dialog,
                    "Format angka tidak valid!\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog,
                    "Error menyimpan produk:\n" + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                    "Error tidak terduga:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    /**
     * Helper method untuk mendapatkan ID dari ComboBox
     *
     * @param comboBox ComboBox yang akan diambil ID-nya
     * @param tableName Nama tabel di database
     * @param idColumn Nama kolom ID
     * @param nameColumn Nama kolom nama/label
     * @return ID dalam bentuk String (UUID)
     * @throws SQLException jika ID tidak ditemukan
     */
    private String getIdFromComboBox(JComboBox<String> comboBox, String tableName,
            String idColumn, String nameColumn) throws SQLException {
        String selectedText = (String) comboBox.getSelectedItem();

        if (selectedText == null || selectedText.startsWith("--")) {
            throw new SQLException("Item belum dipilih dari ComboBox");
        }

        // Query untuk mendapatkan ID berdasarkan nama
        String sql = "SELECT " + idColumn + " FROM " + tableName + " WHERE " + nameColumn + " = ?";

        try (PreparedStatement ps = koneksiDB.prepareStatement(sql)) {
            ps.setString(1, selectedText);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(idColumn);
                }
            }
        }

        throw new SQLException("ID tidak ditemukan untuk: " + selectedText);
    }

    /**
     * Setup permission untuk semua tombol berdasarkan role user
     */
    private void setupPermissions() {
        // Setup tombol Tambah - hanya Admin yang bisa
        UIPermissionHelper.setCreateButton(view.getBtnTambahProduk());

        // Setup tombol Pilih/Beli - hanya yang bisa BUY
        UIPermissionHelper.setBuyButton(view.getBtnPilihProduk());

        // Print info permission ke console (untuk testing)
        System.out.println("\n=== DAFTAR GAME PERMISSIONS ===");
        System.out.println("User: " + user_session.getNamaPersonal());
        System.out.println("Can Create: " + user_session.canCreate());
        System.out.println("Can Update: " + user_session.canUpdate());
        System.out.println("Can Delete: " + user_session.canDelete());
        System.out.println("Can Buy: " + user_session.canBuy());
        System.out.println("================================\n");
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

    private class pindahKeDashboard implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_dashboard();
                view.dispose();
                System.out.println("Navigasi Ke Halaman Dashboard");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Dashboard: " + ex.getMessage(),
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
                System.out.println("Navigasi ke Diskon Mingguan");
            } catch (SQLException ex) {
                System.getLogger(c_daftar_game.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }

    private class pindahKeRiwayatTransaksi implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_riwayat_transaksi();
                view.dispose();
                System.out.println("Navigasi ke Riwayat Transaksi");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Gagal membuka halaman Riwayat Transaksi: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

}
