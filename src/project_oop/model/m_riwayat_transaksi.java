/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.model;

import koneksi.koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class m_riwayat_transaksi {
    
    private final koneksi koneksi;
    
    public m_riwayat_transaksi() throws SQLException {
        this.koneksi = new koneksi();
    }
    
    public List<Object[]> getRiwayatTransaksi(String search, int limit, int offset) throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM get_riwayat_transaksi(?, ?, ?)";
        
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
}
