package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.config.Koneksi;

public class KrsDAO {
    private Connection conn;

    public KrsDAO() {
        this.conn = Koneksi.getKoneksi();
    }

    // Method untuk menyimpan data KRS dan rekap nilai mahasiswa
    public boolean simpanKrs(String nim, String courseCode, String lecturerId, double sikap, double uts, double uas, double akhir, String grade) {
        // Menyiapkan query INSERT dengan banyak parameter '?'
        String sql = "INSERT INTO krs (nim, course_code, lecturer_id, nilai_sikap, nilai_uts, nilai_uas, nilai_akhir, grade) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Memasukkan setiap parameter input ke dalam urutan tanda '?' yang sesuai
            ps.setString(1, nim);
            ps.setString(2, courseCode);
            ps.setString(3, lecturerId); 
            ps.setDouble(4, sikap);
            ps.setDouble(5, uts);
            ps.setDouble(6, uas);
            ps.setDouble(7, akhir);
            ps.setString(8, grade);
            
            // executeUpdate() mengembalikan angka berapa baris yang berhasil ditambahkan. 
            // Jika > 0 berarti sukses.
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error Simpan KRS: " + e.getMessage());
            return false;
        }
    }

    // Method untuk mengambil daftar KRS secara utuh dan menggabungkan beberapa tabel (JOIN)
    public List<Object[]> ambilSemuaKrs() {
        List<Object[]> list = new ArrayList<>(); // Membuat list kosong untuk menampung barisan data
        
        // Query SQL menggunakan fitur JOIN untuk menggabungkan tabel KRS, Mahasiswa, Matakuliah, dan Dosen
        // Ini dilakukan agar kita bisa menampilkan Nama Mahasiswa, bukan cuma NIM-nya saja, dsb.
        String sql = "SELECT krs.nim, mahasiswa.nama AS nama_mhs, " +
                     "matakuliah.course_name AS nama_matkul, matakuliah.sks, " +
                     "krs.nilai_akhir, krs.grade, dosen.nama AS nama_dosen, matakuliah.semester " +
                     "FROM krs " +
                     "JOIN mahasiswa ON krs.nim = mahasiswa.nim " + // Menyambungkan NIM di krs ke NIM di mahasiswa
                     "JOIN matakuliah ON krs.course_code = matakuliah.code " + // Menyambungkan kode MK
                     "JOIN dosen ON krs.lecturer_id = dosen.id"; // Menyambungkan ID Dosen
                     
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) { // Mengeksekusi query SELECT
            
            // Perulangan untuk membaca hasil query baris demi baris
            while (rs.next()) {
                // Memasukkan gabungan data tersebut ke dalam array Object dan menambahkannya ke List
                list.add(new Object[]{
                    rs.getString("nim"),          
                    rs.getString("nama_mhs"),     
                    rs.getString("nama_matkul"),  
                    rs.getInt("sks"),             
                    rs.getDouble("nilai_akhir"),  
                    rs.getString("grade"),        
                    // Jika nama dosen kosong/null dari database, ganti dengan tanda "-"
                    rs.getString("nama_dosen") != null ? rs.getString("nama_dosen") : "-", 
                    rs.getString("semester")      
                });
            }
        } catch (SQLException e) {
            System.out.println("Error Ambil Data KRS: " + e.getMessage());
        }
        return list; // Mengembalikan kumpulan data ke Controller
    }
}