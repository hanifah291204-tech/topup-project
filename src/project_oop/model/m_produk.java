/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package project_oop.model;

import koneksi.koneksi;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import session_user.user_session;

public class m_produk {

    private final koneksi koneksi;

    public m_produk() throws SQLException {
        this.koneksi = new koneksi();
    }

    public List<Object[]> getDaftarKategoriUnik(String search, int limit, int offset) throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM public.daftar_kategori_unik(?, ?, ?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, search);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[5];
                    row[0] = rs.getString("id_kategori_game");
                    row[1] = rs.getString("nama_kategori");
                    row[2] = rs.getInt("total_produk");
                    row[3] = rs.getInt("harga_terendah");
                    row[4] = rs.getInt("harga_tertinggi");
                    data.add(row);
                }
            }
        }

        return data;
    }

    public List<Object[]> getProdukByKategori(String idKategori) throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM public.daftar_produk_by_kategori(?::uuid)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, idKategori);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getString("id_produk");
                    row[1] = rs.getString("nama_token");
                    row[2] = rs.getInt("jumlah_token");
                    row[3] = rs.getInt("harga");
                    row[4] = rs.getInt("diskon");
                    row[5] = rs.getInt("stok");
                    data.add(row);
                }
            }
        }

        return data;
    }
    // method untuk tambah produk ke database
    public void tambahProduk(String idKategoriGame, String idJenisToken,
            int harga, int stok, int jumlahToken) throws SQLException {

        // Validasi user sudah login
        if (user_session.getIdPersonal() == null) {
            throw new SQLException("User belum login! Silakan login terlebih dahulu.");
        }

        // Validasi parameter
        if (idKategoriGame == null || idKategoriGame.trim().isEmpty()) {
            throw new SQLException("ID Kategori Game tidak boleh kosong!");
        }

        if (idJenisToken == null || idJenisToken.trim().isEmpty()) {
            throw new SQLException("ID Jenis Token tidak boleh kosong!");
        }

        if (harga <= 0) {
            throw new SQLException("Harga harus lebih besar dari 0!");
        }

        if (stok < 0) {
            throw new SQLException("Stok tidak boleh negatif!");
        }

        if (jumlahToken <= 0) {
            throw new SQLException("Jumlah token harus lebih besar dari 0!");
        }

        // SQL query untuk insert produk
        String sql = """
        INSERT INTO game_produk 
        (id_kategori_game, id_jenis_token, harga, stok, jumlah_token, id_personal)
        VALUES (?::uuid, ?::uuid, ?, ?, ?, ?)
    """;

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, idKategoriGame);
            ps.setString(2, idJenisToken);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            ps.setInt(5, jumlahToken);
            ps.setInt(6, user_session.getIdPersonal());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Gagal menambahkan produk ke database!");
            }

            System.out.println("✅ Produk berhasil ditambahkan!");
            System.out.println("   Kategori: " + idKategoriGame);
            System.out.println("   Token: " + idJenisToken);
            System.out.println("   Jumlah: " + jumlahToken);
            System.out.println("   Harga: " + harga);
            System.out.println("   Stok: " + stok);

        } catch (SQLException e) {
            System.err.println("❌ Error menambahkan produk: " + e.getMessage());
            throw e;
        }
    }

    public void loadProdukById(String idProduk, project_oop.view.form_produk_dialog dialog)
            throws SQLException {

        String sql = """
            SELECT harga, stok, jumlah_token
            FROM game_produk
            WHERE id_produk = ?::uuid
        """;

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dialog.setHarga(rs.getInt("harga"));
                    dialog.setStok(rs.getInt("stok"));
                    dialog.setJumlahToken(rs.getInt("jumlah_token"));
                }
            }
        }
    }

    public void updateProduk(String idProduk, int harga, int stok, int jumlahToken)
            throws SQLException {

        if (!user_session.isAdmin()) {
            throw new SQLException("Akses ditolak! Hanya admin yang boleh mengedit produk.");
        }

        String sql = """
            UPDATE game_produk
            SET harga = ?, stok = ?, jumlah_token = ?
            WHERE id_produk = ?::uuid
        """;

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, harga);
            ps.setInt(2, stok);
            ps.setInt(3, jumlahToken);
            ps.setString(4, idProduk);
            ps.executeUpdate();
        }
    }

    
    public Object[] getProdukById(String idProduk) throws SQLException {
        String query = """
        SELECT 
            t1.id_produk,
            t2.nama_token,
            t1.jumlah_token,
            t1.harga,
            COALESCE(t1.diskon, 0) as diskon,
            t1.stok,
            t1.id_kategori_game
        FROM game_produk t1
        INNER JOIN jenis_token t2 ON t1.id_jenis_token = t2.id_jenis_token
        WHERE t1.id_produk = ?::uuid
    """;

        try (PreparedStatement ps = koneksi.getConnection().prepareStatement(query)) {
            ps.setString(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("id_produk"),
                        rs.getString("nama_token"),
                        rs.getInt("jumlah_token"),
                        rs.getInt("harga"),
                        rs.getInt("diskon"),
                        rs.getInt("stok"),
                        rs.getString("id_kategori_game")
                    };
                }
            }
        }

        return null;
    }

    public boolean hapusProduk(String idProduk) throws SQLException {
        String query = "DELETE FROM game_produk WHERE id_produk = ?::uuid";

        try (PreparedStatement ps = koneksi.getConnection().prepareStatement(query)) {
            ps.setString(1, idProduk);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }
}

