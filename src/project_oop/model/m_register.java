/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_oop.model;

import koneksi.koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class m_register {
    private final koneksi koneksi;
    public List<Object[]> rows;
    public Map<String, Integer> columns;
    
    public m_register() throws SQLException {
        this.koneksi = new koneksi();
    }
      
    public void registerPembeli(String namaPersonal, String nomorHp, 
                                String username, String password) throws SQLException {
        this.rows = new ArrayList<>();
        this.columns = new HashMap<>();

        String sql = "SELECT * FROM personal.register_pembeli(?, ?::numeric, ?, ?)";
        
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, namaPersonal);
            ps.setString(2, nomorHp);
            ps.setString(3, username);
            ps.setString(4, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                for (int i = 1; i <= columnCount; i++) {
                    this.columns.put(meta.getColumnName(i), i - 1);
                }

                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        row[i - 1] = rs.getObject(i);
                    }
                    this.rows.add(row);
                }
            }
        }
    }
}