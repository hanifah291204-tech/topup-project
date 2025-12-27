/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.model;

import koneksi.koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class m_pesanan {

    private final koneksi koneksi;

    public m_pesanan() throws SQLException {
        this.koneksi = new koneksi();
    }

    public List<Object[]> getDaftarPesanan(String search, int limit, int offset) throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM public.daftar_pesanan(?, ?, ?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, search);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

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

    public boolean updateStatusPesanan(String idPesanan, String statusBaru) throws SQLException {
        String sql = "SELECT update_status_pesanan(?::uuid, ?)";
        
        koneksi k = new koneksi();
        PreparedStatement ps = k.prepareStatement(sql);
        ps.setString(1, idPesanan);
        ps.setString(2, statusBaru);
        
        ResultSet rs = ps.executeQuery();
        boolean success = false;
        if (rs.next()) {
            success = rs.getBoolean(1);
        }
        
        rs.close();
        k.close();
        
        return success;
    }

    public void hapusPesanan(String id) throws SQLException {
        String sql = "DELETE FROM pesanan WHERE id_pesanan = ?::uuid";
        
        koneksi k = new koneksi();
        PreparedStatement ps = k.prepareStatement(sql);
        ps.setString(1, id);
        ps.executeUpdate();
        ps.close();
        k.close();
    }
}