package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.config.Koneksi;
import siakad.model.Student;

public class StudentDAO {
    private Connection conn;

    public StudentDAO() {
        this.conn = Koneksi.getKoneksi();
    }

    public boolean tambah(Student mhs) {
        String sql = "INSERT INTO mahasiswa (id, nim, nama, jurusan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mhs.getid());
            ps.setString(2, mhs.getNim());
            ps.setString(3, mhs.getNama());
            ps.setString(4, mhs.getJurusan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Tambah: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah(Student mhs) {
        String sql = "UPDATE mahasiswa SET nama = ?, jurusan = ? WHERE nim = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mhs.getNama());
            ps.setString(2, mhs.getJurusan());
            ps.setString(3, mhs.getNim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Ubah: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus(String nim) {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Hapus: " + e.getMessage());
            return false;
        }
    }

    public List<Student> ambilDataPaging(String keyword, int limit, int offset) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ? LIMIT ? OFFSET ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setInt(3, limit);
            ps.setInt(4, offset);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                        rs.getString("id"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("jurusan")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error Ambil Data Paging: " + e.getMessage());
        }
        return list;
    }

    public int hitungTotalData(String keyword) {
        String sql = "SELECT COUNT(*) FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error Hitung Total: " + e.getMessage());
        }
        return 0;
    }

    public List<Student> ambilSemuaData() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                    rs.getString("id"),
                    rs.getString("nim"),
                    rs.getString("nama"),
                    rs.getString("jurusan")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error Ambil Semua Student: " + e.getMessage());
        }
        return list;
    }
}