/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_oop.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import project_oop.model.m_user;
import project_oop.view.login;
import session_user.user_session;
import project_oop.view.daftar_game;
import project_oop.controller.c_register;
//import sun.security.util.Password;

/**
 *
 * @author Lorem Ipsum25
 */
public class c_user {

    private login v_lg_objct;
    private String username;
    private String password;

    private m_user model;

    public c_user() throws SQLException {
        v_lg_objct = new login();
        this.model = new m_user();
        v_lg_objct.setVisible(true);
        v_lg_objct.login_btn().addActionListener(new btn_login_listener());
        v_lg_objct.getBtnRegisterLink().addActionListener(new RegisterLinkListener());
    }

    private class btn_login_listener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            username = v_lg_objct.get_username().getText();
            password = v_lg_objct.get_password().getText();

            if (username.trim().isEmpty() || password.trim().isEmpty()) {
                v_lg_objct.label_info().setText("Username dan password tidak boleh kosong");
                return;
            }

            try {
                // Panggil method yang langsung set rows dan columns
                model.get_login_personal(username, password);

                List<Object[]> rows = model.rows;
                Map<String, Integer> col = model.columns;

                if (rows != null && !rows.isEmpty()) {
                    Object[] firstRow = rows.get(0);

                    // Akses berdasarkan nama kolom
                    Boolean success = (Boolean) firstRow[col.get("success")];
                    String message = (String) firstRow[col.get("message")];

                    if (success != null && success) {
                        // Login berhasil
                        Integer idPersonal = (Integer) firstRow[col.get("id_personal")];
                        String userUsername = (String) firstRow[col.get("username")];
                        String namaPersonal = (String) firstRow[col.get("nama_personal")];

                        // Kumpulkan semua peran
                        List<Integer> idPeranList = new ArrayList<>();
                        List<String> peranList = new ArrayList<>();
                        List<Integer> idPeranPenggunaList = new ArrayList<>();

                        for (Object[] row : rows) {
                            Integer idPeran = (Integer) row[col.get("id_peran")];
                            String peran = (String) row[col.get("peran")];
                            Integer idPeranPengguna = (Integer) row[col.get("id_peran_pengguna")];

                            if (idPeran != null) {
                                idPeranList.add(idPeran);
                            }
                            if (peran != null) {
                                peranList.add(peran);
                            }
                            if (idPeranPengguna != null) {
                                idPeranPenggunaList.add(idPeranPengguna);
                            }
                        }

                        // Simpan ke session
                        user_session.setIdPersonal(idPersonal);
                        user_session.setUsername(userUsername);
                        user_session.setNamaPersonal(namaPersonal);
                        user_session.setIdPeranList(idPeranList);
                        user_session.setPeranList(peranList);

                        System.out.println("Login berhasil! User: " + namaPersonal);
                        System.out.println("Peran: " + String.join(", ", peranList));

                        // Print user info dan permissions
                        user_session.printUserInfo();

                        new c_dashboard();
                        v_lg_objct.setVisible(false);

                    } else {
                        v_lg_objct.label_info().setText(message != null ? message : "Login gagal");
                    }

                } else {
                    v_lg_objct.label_info().setText("Login gagal");
                }

            } catch (SQLException ex) {
                Logger.getLogger(c_user.class.getName()).log(Level.SEVERE, null, ex);
                v_lg_objct.label_info().setText("Error koneksi database");
            } catch (Exception ex) {
                Logger.getLogger(c_user.class.getName()).log(Level.SEVERE, null, ex);
                v_lg_objct.label_info().setText("Terjadi kesalahan: " + ex.getMessage());
            }
        }
    }
    // Listener untuk link registrasi

    private class RegisterLinkListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                new c_register(); // Buka form registrasi
                v_lg_objct.dispose(); // Tutup form login
            } catch (SQLException ex) {
                Logger.getLogger(c_user.class.getName()).log(Level.SEVERE, null, ex);
                v_lg_objct.label_info().setText("Error: Tidak dapat membuka form registrasi");
            }
        }
    }
}
