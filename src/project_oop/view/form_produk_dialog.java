package project_oop.view;

import javax.swing.*;
import java.awt.*;
import com.formdev.flatlaf.FlatClientProperties;
import java.sql.SQLException;
import project_oop.model.m_produk;

public class form_produk_dialog extends JDialog {

    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbJenisToken;
    private JTextField txtHarga;
    private JSpinner spnStok;
    private JSpinner spnJumlahToken;
    private JButton btnSimpan;
    private JButton btnBatal;
    private String idProduk;  // Tambahkan field ini di bagian atas class
    private boolean dataChanged = false;  // Tambahkan field ini juga

    // Constructor untuk mode INSERT (tambah baru)
    public form_produk_dialog(JFrame parent) {
        this(parent, null);
    }

    // Constructor untuk mode UPDATE (edit)
    public form_produk_dialog(JFrame parent, String idProduk) {
        super(parent, idProduk == null ? "Tambah Produk" : "Edit Produk", true); // true = modal
        initComponents();
        setLocationRelativeTo(parent);
    }

    public form_produk_dialog(Frame parent, String title, String idProduk, Object[] produkData) {
        super(parent, title, true); // true = modal
        this.idProduk = idProduk;

        initComponents();

        // Load data produk untuk mode edit
        if (produkData != null && produkData.length >= 6) {
            // produkData[0] = id_produk (skip, sudah ada di parameter)
            // produkData[1] = nama_token
            // produkData[2] = jumlah_token
            // produkData[3] = harga
            // produkData[4] = diskon (skip untuk sekarang)
            // produkData[5] = stok

            spnJumlahToken.setValue(produkData[2]);
            txtHarga.setText(produkData[3].toString());
            spnStok.setValue(produkData[5]);

            // Disable combo box karena mode edit (kategori & token tidak bisa diubah)
            cmbKategori.setEnabled(false);
            cmbJenisToken.setEnabled(false);
        }

        // Setup action listener untuk tombol simpan
        setupSaveButton();

        setLocationRelativeTo(parent);
    }

    private void setupSaveButton() {
        btnSimpan.addActionListener(e -> {
            try {
                // Validasi input
                if (txtHarga.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Harga tidak boleh kosong!",
                            "Validasi Error",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int harga = Integer.parseInt(txtHarga.getText().trim());
                int stok = (Integer) spnStok.getValue();
                int jumlahToken = (Integer) spnJumlahToken.getValue();

                if (harga <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Harga harus lebih dari 0!",
                            "Validasi Error",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (stok < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Stok tidak boleh negatif!",
                            "Validasi Error",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (jumlahToken <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Jumlah token harus lebih dari 0!",
                            "Validasi Error",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Update produk ke database
                m_produk model = new m_produk();
                model.updateProduk(idProduk, harga, stok, jumlahToken);

                dataChanged = true;
                dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Format harga tidak valid! Gunakan angka saja.",
                        "Validasi Error",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saat menyimpan: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }

    // ===== SETTER TAMBAHAN UNTUK MODE EDIT =====
    public void setHarga(int harga) {
        txtHarga.setText(String.valueOf(harga));
    }

    public void setStok(int stok) {
        spnStok.setValue(stok);
    }

    public void setJumlahToken(int jumlahToken) {
        spnJumlahToken.setValue(jumlahToken);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setSize(520, 550);
        setResizable(false);

        // Panel utama dengan padding
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Title
        JLabel lblTitle = new JLabel(getTitle());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 8, 8, 8);

        // ===== KATEGORI GAME =====
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel lblKategori = new JLabel("Kategori Game:");
        lblKategori.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(lblKategori, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        cmbKategori = new JComboBox<>();
        cmbKategori.setPreferredSize(new Dimension(300, 35));
        cmbKategori.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Pilih kategori game...");
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainPanel.add(cmbKategori, gbc);

        // ===== JENIS TOKEN =====
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel lblToken = new JLabel("Jenis Token:");
        lblToken.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(lblToken, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        cmbJenisToken = new JComboBox<>();
        cmbJenisToken.setPreferredSize(new Dimension(300, 35));
        cmbJenisToken.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Pilih jenis token...");
        cmbJenisToken.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainPanel.add(cmbJenisToken, gbc);

        // ===== JUMLAH TOKEN =====
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        JLabel lblJumlahToken = new JLabel("Jumlah Token:");
        lblJumlahToken.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(lblJumlahToken, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        SpinnerNumberModel jumlahTokenModel = new SpinnerNumberModel(0, 0, 999999, 1);
        spnJumlahToken = new JSpinner(jumlahTokenModel);
        spnJumlahToken.setPreferredSize(new Dimension(300, 35));
        spnJumlahToken.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Format spinner agar tidak ada separator ribuan
        JSpinner.NumberEditor editorJumlah = new JSpinner.NumberEditor(spnJumlahToken, "#");
        spnJumlahToken.setEditor(editorJumlah);

        mainPanel.add(spnJumlahToken, gbc);

        // ===== HARGA =====
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.3;
        JLabel lblHarga = new JLabel("Harga:");
        lblHarga.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(lblHarga, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        txtHarga = new JTextField();
        txtHarga.setPreferredSize(new Dimension(300, 35));
        txtHarga.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: 50000");
        txtHarga.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainPanel.add(txtHarga, gbc);

        // ===== STOK =====
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.3;
        JLabel lblStok = new JLabel("Stok:");
        lblStok.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(lblStok, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(0, 0, 99999, 1);
        spnStok = new JSpinner(spinnerModel);
        spnStok.setPreferredSize(new Dimension(300, 35));
        spnStok.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Format spinner agar tidak ada separator ribuan
        JSpinner.NumberEditor editorStok = new JSpinner.NumberEditor(spnStok, "#");
        spnStok.setEditor(editorStok);

        mainPanel.add(spnStok, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // ===== PANEL TOMBOL =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        buttonPanel.setBackground(Color.WHITE);

        btnBatal = new JButton("Batal");
        btnBatal.setPreferredSize(new Dimension(100, 35));
        btnBatal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBatal.setBackground(new Color(156, 163, 175));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFocusPainted(false);
        btnBatal.addActionListener(e -> dispose());

        btnSimpan = new JButton("Simpan");
        btnSimpan.setPreferredSize(new Dimension(100, 35));
        btnSimpan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSimpan.setBackground(new Color(34, 197, 94));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);

        buttonPanel.add(btnBatal);
        buttonPanel.add(btnSimpan);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // ===== GETTERS =====
    public JComboBox<String> getCmbKategori() {
        return cmbKategori;
    }

    public JComboBox<String> getCmbJenisToken() {
        return cmbJenisToken;
    }

    public JTextField getTxtHarga() {
        return txtHarga;
    }

    public JSpinner getSpnStok() {
        return spnStok;
    }

    public JSpinner getSpnJumlahToken() {
        return spnJumlahToken;
    }

    public JButton getBtnSimpan() {
        return btnSimpan;
    }

    public JButton getBtnBatal() {
        return btnBatal;
    }

    // ===== METHOD HELPER =====
    // Method helper untuk set data saat edit
    public void setDataProduk(String kategori, String jenisToken, int jumlahToken, String harga, int stok) {
        cmbKategori.setSelectedItem(kategori);
        cmbJenisToken.setSelectedItem(jenisToken);
        spnJumlahToken.setValue(jumlahToken);
        txtHarga.setText(harga);
        spnStok.setValue(stok);
    }

    public boolean isDataChanged() {
        return dataChanged;
    }
}
