/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import koneksi.koneksi;
import session_user.user_session;

public class form_beli_dan_bayar extends JDialog {
    
    private boolean pembayaranBerhasil = false;
    private String idProduk;
    private String namaProduk;
    private int hargaSatuan;
    private int stokTersedia;
    
    // UI Components
    private JLabel lblProduk;
    private JLabel lblHargaSatuan;
    private JLabel lblStokTersedia;
    private JSpinner spnJumlah;
    private JLabel lblTotalHarga;
    private JTextField txtIdGame;
    private JTextField txtServerGame;
    private JComboBox<String> cmbMetodePembayaran;
    private JTextField txtNomorPembayaran;
    private JButton btnBayar;
    private JButton btnBatal;
    
    public form_beli_dan_bayar(Frame parent, String idProduk, String namaProduk, int hargaSatuan, int stokTersedia) {
        super(parent, "Form Pembelian & Pembayaran", true);
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.hargaSatuan = hargaSatuan;
        this.stokTersedia = stokTersedia;
        
        initComponents();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setSize(600, 600);
        
        // Panel Form
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        int row = 0;
        
        // === SECTION 1: INFO PRODUK ===
        JLabel lblSectionProduk = new JLabel("📦 Informasi Produk");
        lblSectionProduk.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(lblSectionProduk, gbc);
        gbc.gridwidth = 1;
        row++;
        
        // Produk
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Produk:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        lblProduk = new JLabel(namaProduk);
        lblProduk.setFont(new Font("Arial", Font.BOLD, 14));
        panelForm.add(lblProduk, gbc);
        row++;
        
        // Harga Satuan
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Harga Satuan:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        lblHargaSatuan = new JLabel(String.format("Rp %,d", hargaSatuan));
        lblHargaSatuan.setFont(new Font("Arial", Font.BOLD, 14));
        panelForm.add(lblHargaSatuan, gbc);
        row++;
        
        // Stok Tersedia
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Stok Tersedia:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        lblStokTersedia = new JLabel(String.valueOf(stokTersedia));
        lblStokTersedia.setFont(new Font("Arial", Font.BOLD, 14));
        panelForm.add(lblStokTersedia, gbc);
        row++;
        
        // Jumlah Beli
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Jumlah Beli:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, stokTersedia, 1);
        spnJumlah = new JSpinner(spinnerModel);
        spnJumlah.setPreferredSize(new Dimension(200, 30));
        spnJumlah.addChangeListener(e -> updateTotalHarga());
        panelForm.add(spnJumlah, gbc);
        row++;
        
        // Total Harga
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Total Harga:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        lblTotalHarga = new JLabel(String.format("Rp %,d", hargaSatuan));
        lblTotalHarga.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalHarga.setForeground(new Color(34, 139, 34));
        panelForm.add(lblTotalHarga, gbc);
        row++;
        
        // Separator
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;
        row++;
        
        // === SECTION 2: DATA AKUN GAME ===
        JLabel lblSectionGame = new JLabel("🎮 Data Akun Game");
        lblSectionGame.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(lblSectionGame, gbc);
        gbc.gridwidth = 1;
        row++;
        
        // ID Game
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("ID Game / UID:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        txtIdGame = new JTextField(20);
        panelForm.add(txtIdGame, gbc);
        row++;
        
        // Server Game
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Server Game:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        txtServerGame = new JTextField(20);
        panelForm.add(txtServerGame, gbc);
        row++;
        
        // Separator
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;
        row++;
        
        // === SECTION 3: PEMBAYARAN ===
        JLabel lblSectionPembayaran = new JLabel("💳 Metode Pembayaran");
        lblSectionPembayaran.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panelForm.add(lblSectionPembayaran, gbc);
        gbc.gridwidth = 1;
        row++;
        
        // Metode Pembayaran
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Metode Pembayaran:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        cmbMetodePembayaran = new JComboBox<>(new String[]{
            "DANA", "OVO", "GoPay", "ShopeePay", 
            "Bank BCA", "Bank Mandiri", "Bank BRI", "Bank BNI"
        });
        panelForm.add(cmbMetodePembayaran, gbc);
        row++;
        
        // Nomor Pembayaran
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Nomor HP / Rekening:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row;
        txtNomorPembayaran = new JTextField(20);
        panelForm.add(txtNomorPembayaran, gbc);
        row++;
        
        add(panelForm, BorderLayout.CENTER);
        
        // Panel Button
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> dispose());
        
        btnBayar = new JButton("Bayar Sekarang");
        btnBayar.setBackground(new Color(34, 139, 34));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFocusPainted(false);
        btnBayar.addActionListener(e -> prosesPembayaran());
        
        panelButton.add(btnBatal);
        panelButton.add(btnBayar);
        add(panelButton, BorderLayout.SOUTH);
    }
    
    private void updateTotalHarga() {
        int jumlah = (Integer) spnJumlah.getValue();
        int total = hargaSatuan * jumlah;
        lblTotalHarga.setText(String.format("Rp %,d", total));
    }
    
    private void prosesPembayaran() {
        // Validasi input
        String idGame = txtIdGame.getText().trim();
        String serverGame = txtServerGame.getText().trim();
        String metodePembayaran = (String) cmbMetodePembayaran.getSelectedItem();
        String nomorPembayaran = txtNomorPembayaran.getText().trim();
        int jumlahBeli = (Integer) spnJumlah.getValue();
        
        if (idGame.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "ID Game harus diisi!",
                "Validasi Error",
                JOptionPane.WARNING_MESSAGE);
            txtIdGame.requestFocus();
            return;
        }
        
        if (serverGame.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Server Game harus diisi!",
                "Validasi Error",
                JOptionPane.WARNING_MESSAGE);
            txtServerGame.requestFocus();
            return;
        }
        
        if (nomorPembayaran.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Nomor Pembayaran harus diisi!",
                "Validasi Error",
                JOptionPane.WARNING_MESSAGE);
            txtNomorPembayaran.requestFocus();
            return;
        }
        
        if (!nomorPembayaran.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                "Nomor Pembayaran harus berupa angka!",
                "Validasi Error",
                JOptionPane.WARNING_MESSAGE);
            txtNomorPembayaran.requestFocus();
            return;
        }
        
        if (jumlahBeli > stokTersedia) {
            JOptionPane.showMessageDialog(this,
                "Stok tidak mencukupi! Stok tersedia: " + stokTersedia,
                "Peringatan",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Simpan ke database
        if (simpanPesanan(jumlahBeli, idGame, serverGame, metodePembayaran, nomorPembayaran)) {
            pembayaranBerhasil = true;
            dispose();
        }
    }
    
    private boolean simpanPesanan(int jumlah, String idGame, String serverGame, 
                                   String metodePembayaran, String nomorPembayaran) {
        try {
            koneksi k = new koneksi();
            String sql = "SELECT * FROM tambah_pesanan_lengkap(?::uuid, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = k.prepareStatement(sql);
            ps.setString(1, idProduk);
            ps.setInt(2, jumlah);
            ps.setInt(3, user_session.getIdPersonal());
            ps.setString(4, idGame);
            ps.setString(5, serverGame);
            ps.setString(6, metodePembayaran);
            ps.setString(7, nomorPembayaran);
            
            ResultSet rs = ps.executeQuery();
            boolean success = false;
            String message = "";
            
            if (rs.next()) {
                success = rs.getBoolean("success");
                message = rs.getString("message");
            }
            
            if (!success) {
                JOptionPane.showMessageDialog(this, 
                    message, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            k.close();
            
            return success;
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error saat menyimpan pesanan: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public boolean isPembayaranBerhasil() {
        return pembayaranBerhasil;
    }
}