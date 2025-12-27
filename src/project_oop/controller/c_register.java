package project_oop.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import project_oop.model.m_register;
import project_oop.view.register;

public class c_register {
    private register viewRegister;
    private m_register model;
    
    public c_register() throws SQLException {
        this.viewRegister = new register();
        this.model = new m_register();
        
        // Setup view
        this.viewRegister.setVisible(true);
        this.viewRegister.setLocationRelativeTo(null); // Center on screen
        
        // Add action listeners
        this.viewRegister.getBtnDaftar().addActionListener(new DaftarListener());
        this.viewRegister.getBtnKembali().addActionListener(new KembaliListener());
    }
    
    // ========================================
    // Listener untuk tombol DAFTAR
    // ========================================
    private class DaftarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Ambil data dari form
            String nama = viewRegister.getTxtNama().getText().trim();
            String nomorHp = viewRegister.getTxtNohp().getText().trim();
            String username = viewRegister.getTxtUsername().getText().trim();
            String password = new String(viewRegister.getTxtPassword().getPassword());
            String confirmPassword = new String(viewRegister.getTxtConfirmPassword().getPassword());
            
            // Reset error message
            viewRegister.getLblInfo().setText("");
            
            // ========================================
            // VALIDASI INPUT
            // ========================================
            
            // Validasi 1: Field tidak boleh kosong
            if (nama.isEmpty()) {
                viewRegister.getLblInfo().setText("Nama lengkap tidak boleh kosong!");
                viewRegister.getTxtNama().requestFocus();
                return;
            }
            
            if (nomorHp.isEmpty()) {
                viewRegister.getLblInfo().setText("Nomor HP tidak boleh kosong!");
                viewRegister.getTxtNohp().requestFocus();
                return;
            }
            
            if (username.isEmpty()) {
                viewRegister.getLblInfo().setText("Username tidak boleh kosong!");
                viewRegister.getTxtUsername().requestFocus();
                return;
            }
            
            if (password.isEmpty()) {
                viewRegister.getLblInfo().setText("Password tidak boleh kosong!");
                viewRegister.getTxtPassword().requestFocus();
                return;
            }
            
            if (confirmPassword.isEmpty()) {
                viewRegister.getLblInfo().setText("Konfirmasi password tidak boleh kosong!");
                viewRegister.getTxtConfirmPassword().requestFocus();
                return;
            }
            
            // Validasi 2: Format nomor HP (hanya angka, 10-15 digit)
            if (!nomorHp.matches("\\d{10,15}")) {
                viewRegister.getLblInfo().setText("Nomor HP tidak valid! Harus 10-15 digit angka.");
                viewRegister.getTxtNohp().requestFocus();
                return;
            }
            
            // Validasi 3: Username (minimal 4 karakter, alphanumeric + underscore)
            if (username.length() < 4) {
                viewRegister.getLblInfo().setText("Username minimal 4 karakter!");
                viewRegister.getTxtUsername().requestFocus();
                return;
            }
            
            if (!username.matches("^[a-zA-Z0-9_]+$")) {
                viewRegister.getLblInfo().setText("Username hanya boleh huruf, angka, dan underscore!");
                viewRegister.getTxtUsername().requestFocus();
                return;
            }
            
            // Validasi 4: Password minimal 6 karakter
            if (password.length() < 6) {
                viewRegister.getLblInfo().setText("Password minimal 6 karakter!");
                viewRegister.getTxtPassword().requestFocus();
                return;
            }
            
            // Validasi 5: Password dan konfirmasi harus sama
            if (!password.equals(confirmPassword)) {
                viewRegister.getLblInfo().setText("Password dan konfirmasi password tidak cocok!");
                viewRegister.getTxtConfirmPassword().requestFocus();
                return;
            }
            
            // ========================================
            // PROSES REGISTRASI
            // ========================================
            try {
                // Call model to register
                model.registerPembeli(nama, nomorHp, username, password);
                
                List<Object[]> rows = model.rows;
                Map<String, Integer> col = model.columns;
                
                if (rows != null && !rows.isEmpty()) {
                    Object[] firstRow = rows.get(0);
                    
                    // Get result from database function
                    Boolean success = (Boolean) firstRow[col.get("success")];
                    String message = (String) firstRow[col.get("message")];
                    
                    if (success != null && success) {
                        // ========================================
                        // REGISTRASI BERHASIL
                        // ========================================
                        JOptionPane.showMessageDialog(
                            viewRegister,
                            message,
                            "Registrasi Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        
                        // Kembali ke halaman login
                        try {
                            new c_user();
                            viewRegister.dispose();
                        } catch (SQLException ex) {
                            Logger.getLogger(c_register.class.getName()).log(Level.SEVERE, null, ex);
                        }
                        
                    } else {
                        // ========================================
                        // REGISTRASI GAGAL (duplicate username/HP, dll)
                        // ========================================
                        viewRegister.getLblInfo().setText(message != null ? message : "Registrasi gagal");
                    }
                } else {
                    viewRegister.getLblInfo().setText("Terjadi kesalahan saat registrasi");
                }
                
            } catch (SQLException ex) {
                Logger.getLogger(c_register.class.getName()).log(Level.SEVERE, null, ex);
                viewRegister.getLblInfo().setText("Error database: " + ex.getMessage());
            }
        }
    }
    
    // ========================================
    // Listener untuk tombol KEMBALI
    // ========================================
    private class KembaliListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_user(); // Buka login form
                viewRegister.dispose(); // Tutup form registrasi
            } catch (SQLException ex) {
                Logger.getLogger(c_register.class.getName()).log(Level.SEVERE, null, ex);
                JOptionPane.showMessageDialog(
                    viewRegister,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
