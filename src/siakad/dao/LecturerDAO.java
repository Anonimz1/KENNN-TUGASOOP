package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.config.Koneksi;
import siakad.model.Lecturer;

public class LecturerDAO {
    private Connection conn;

    public LecturerDAO() {
        this.conn = Koneksi.getKoneksi();
    }

    public boolean tambah(Lecturer dsn) {
        String sql = "INSERT INTO dosen (id, nidn, nama, bidang) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dsn.getid());
            ps.setString(2, dsn.getNidn());
            ps.setString(3, dsn.getNama());
            ps.setString(4, dsn.getBidang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Dosen Tambah: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah(Lecturer dsn) {
        String sql = "UPDATE dosen SET nama = ?, bidang = ? WHERE nidn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dsn.getNama());
            ps.setString(2, dsn.getBidang());
            ps.setString(3, dsn.getNidn());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Dosen Ubah: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus(String nidn) {
        String sql = "DELETE FROM dosen WHERE nidn = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Dosen Hapus: " + e.getMessage());
            return false;
        }
    }

    public List<Lecturer> ambilData() {
        List<Lecturer> list = new ArrayList<>();
        String sql = "SELECT * FROM dosen";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Lecturer(
                    rs.getString("id"),
                    rs.getString("nidn"),
                    rs.getString("nama"),
                    rs.getString("bidang")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error Ambil Data Dosen: " + e.getMessage());
        }
        return list;
    }
}