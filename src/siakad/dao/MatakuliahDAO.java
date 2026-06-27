package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.config.Koneksi;
import siakad.model.Course; // Untuk MatakuliahDAO menggunakan model Course. (Untuk LecturerDAO menggunakan model Lecturer)

public class MatakuliahDAO {
    private Connection conn;

    public MatakuliahDAO() {
        this.conn = Koneksi.getKoneksi();
    }

    // Menambah data mata kuliah
    public boolean tambah(Course mk) {
        String sql = "INSERT INTO matakuliah (code, course_name, sks, semester) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mk.getCode());
            ps.setString(2, mk.getCourseName());
            ps.setInt(3, mk.getSks()); // menggunakan setInt karena tipe datanya integer di database
            ps.setInt(4, mk.getSemester());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error MK Tambah: " + e.getMessage());
            return false;
        }
    }

    // Memperbarui data mata kuliah berdasarkan Kode (code)
    public boolean ubah(Course mk) {
        String sql = "UPDATE matakuliah SET course_name = ?, sks = ?, semester = ? WHERE code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mk.getCourseName());
            ps.setInt(2, mk.getSks());
            ps.setInt(3, mk.getSemester());
            ps.setString(4, mk.getCode()); // Kode berada di posisi '?' ke-4 sebagai syarat WHERE
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error MK Ubah: " + e.getMessage());
            return false;
        }
    }

    // Menghapus data mata kuliah
    public boolean hapus(String code) {
        String sql = "DELETE FROM matakuliah WHERE code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error MK Hapus: " + e.getMessage());
            return false;
        }
    }

    // Mengambil seluruh data mata kuliah
    public List<Course> ambilData() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM matakuliah";
        // Menggunakan PreparedStatement untuk mengeksekusi dan ResultSet untuk membaca baris hasilnya
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            // Selama masih ada baris data selanjutnya, terus lakukan perulangan
            while (rs.next()) {
                // Bungkus tiap baris data ke dalam bentuk objek Course dan masukkan ke list
                list.add(new Course(
                    rs.getString("code"),        // Mengambil isi dari kolom 'code'
                    rs.getString("course_name"), // Mengambil isi dari kolom 'course_name'
                    rs.getInt("sks"),            // Mengambil angka dari kolom 'sks'
                    rs.getInt("semester")        // Mengambil angka dari kolom 'semester'
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error Ambil Data MK: " + e.getMessage());
        }
        return list; // Kembalikan list yang sudah berisi daftar objek ke Controller
    }
}