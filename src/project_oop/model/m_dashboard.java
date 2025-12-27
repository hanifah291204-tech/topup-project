/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.model;

/**
 *
 * @author MyBook Z Series
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import koneksi.koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import koneksi.koneksi;

public class m_dashboard {

    private final koneksi koneksi;

    public m_dashboard() throws SQLException {
        this.koneksi = new koneksi();
    }

    public List<Object[]> getDaftarPesanan(String search, int limit, int offset) throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM public.daftar_produk2(?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, search);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        row[i - 1] = rs.getObject(i);
                    }
                    data.add(row);
                }
            }
        }

        return data;
    }

    public void hapusProduk(String id) {
        // Logic edit produk
        System.out.println("Hapus produk: " + id);
    }
    public void hapusKategoriProduk(String id) {
        // Logic edit produk
        System.out.println("Hapus produk: " + id);
    }
}