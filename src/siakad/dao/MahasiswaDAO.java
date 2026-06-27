package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.config.Koneksi;
import siakad.model.Student;

public class MahasiswaDAO { // Berlaku juga untuk StudentDAO
    private Connection conn;

    public MahasiswaDAO() {
        this.conn = Koneksi.getKoneksi();
    }

    // Method Insert: Menambahkan data mahasiswa baru
    public boolean tambah(Student mhs) {
        String sql = "INSERT INTO mahasiswa (id, nim, nama, jurusan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Mengambil data dari objek Student menggunakan fungsi 'get' untuk mengisi query
            ps.setString(1, mhs.getid());
            ps.setString(2, mhs.getNim());
            ps.setString(3, mhs.getNama());
            ps.setString(4, mhs.getJurusan());
            return ps.executeUpdate() > 0; // Eksekusi dan cek keberhasilan
        } catch (SQLException e) {
            System.out.println("Error Tambah: " + e.getMessage());
            return false;
        }
    }

    // Method Update: Mengubah data mahasiswa berdasarkan NIM
    public boolean ubah(Student mhs) {
        // NIM dijadikan acuan (WHERE) agar tidak semua mahasiswa ikut terubah datanya
        String sql = "UPDATE mahasiswa SET nama = ?, jurusan = ? WHERE nim = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mhs.getNama());
            ps.setString(2, mhs.getJurusan());
            ps.setString(3, mhs.getNim()); // NIM ditempatkan di akhir (tanda '?' ke-3)
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Ubah: " + e.getMessage());
            return false;
        }
    }

    // Method Delete: Menghapus data mahasiswa
    public boolean hapus(String nim) {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            return ps.executeUpdate() > 0; // Mengeksekusi perintah DELETE
        } catch (SQLException e) {
            System.out.println("Error Hapus: " + e.getMessage());
            return false;
        }
    }

    // Method SELECT dengan Paginasi (Limit & Offset) dan Pencarian (Keyword)
    public List<Student> ambilDataPaging(String keyword, int limit, int offset) {
        List<Student> list = new ArrayList<>();
        // Menggunakan klausa LIKE untuk mencari teks mirip. LIMIT untuk membatasi jumlah data, OFFSET untuk mulai dari baris ke berapa
        String sql = "SELECT * FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ? LIMIT ? OFFSET ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Tanda % digunakan sebagai wildcard (mencari huruf di awal, tengah, atau akhir kata)
            ps.setString(1, "%" + keyword + "%"); 
            ps.setString(2, "%" + keyword + "%");
            ps.setInt(3, limit);   // Memasukkan angka batas per halaman
            ps.setInt(4, offset);  // Memasukkan angka baris lompatan
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Membuat objek Student baru dari setiap baris data yang ditemukan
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

    // Method untuk menghitung ada berapa total jumlah mahasiswa di database (sering digunakan untuk menghitung jumlah total halaman paginasi)
    public int hitungTotalData(String keyword) {
        // COUNT(*) adalah fungsi SQL untuk menghitung jumlah baris data
        String sql = "SELECT COUNT(*) FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1); // Mengembalikan nilai hasil perhitungan tersebut (ada di kolom pertama / indeks 1)
                }
            }
        } catch (SQLException e) {
            System.out.println("Error Hitung Total: " + e.getMessage());
        }
        return 0; // Jika gagal, anggap jumlah datanya 0
    }
}