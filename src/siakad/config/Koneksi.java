package siakad.config; // Menentukan lokasi folder/package dari file ini

// Mengimport library Java bawaan untuk kebutuhan manajemen database SQL
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    // Menyiapkan variabel bertipe Connection untuk menyimpan status koneksi database
    // Dibuat 'private static' agar hanya bisa diakses di kelas ini dan nilainya tetap (Singleton)
    private static Connection koneksi;
    
    // Method untuk mengambil atau membuka koneksi ke database
    public static Connection getKoneksi() {
        // Cek apakah koneksi belum pernah dibuat sebelumnya
        if (koneksi == null) { 
            try {
                // Alamat database MySQL (host: localhost, port: 3306, nama database: siakad_mini)
                String url = "jdbc:mysql://localhost:3306/siakad_mini";
                // Username default untuk mengakses MySQL
                String user = "root"; 
                // Password default MySQL
                String password = "";

                // Mendaftarkan / mengaktifkan Driver MySQL Connector Java agar dikenali oleh sistem
                DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
                
                // Melakukan koneksi ke database menggunakan URL, User, dan Password yang sudah ditentukan
                koneksi = DriverManager.getConnection(url, user, password);
                
                // Menampilkan pesan sukses di console jika koneksi berhasil tersambung
                System.out.println("Koneksi ke Database Berhasil!");
            } catch (SQLException e) {
                // Menangkap error jika koneksi gagal (misal: MySQL mati atau salah ketik nama DB)
                // lalu menampilkan pesan errornya di console
                System.out.println("Koneksi Gagal: " + e.getMessage());
            }
        }
        // Mengembalikan objek koneksi yang sudah berhasil dibuat atau yang sudah ada
        return koneksi;
    }
    
    // Method main, digunakan khusus untuk melakukan uji coba (testing) koneksi secara mandiri
    public static void main(String[] args) {
        // Memanggil method getKoneksi untuk menguji apakah aplikasi bisa terhubung ke database
        getKoneksi(); 
    }
}