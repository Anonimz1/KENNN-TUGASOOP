package siakad.dao; // Folder tempat file ini berada

import java.sql.*; // Mengimpor semua class yang dibutuhkan untuk database (Connection, PreparedStatement, ResultSet)
import siakad.config.Koneksi; // Mengimpor class Koneksi untuk menyambung ke database

public class UserDAO {
    // Variabel untuk menyimpan jalur koneksi ke database
    private Connection conn;

    // Constructor: otomatis dijalankan saat objek UserDAO dibuat
    public UserDAO() {
        this.conn = Koneksi.getKoneksi(); // Meminta koneksi dari class Koneksi
        createUsersTableIfNotExists(); // Otomatis mengecek dan membuat tabel users jika belum ada
    }

    // Method privat untuk membuat tabel 'users' secara otomatis jika database masih kosong
    private void createUsersTableIfNotExists() {
        if (conn == null) return; // Jika gagal konek database, hentikan proses
        
        // Query SQL untuk membuat tabel dengan kolom username (sebagai Primary Key), password, dan role
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                   + "username VARCHAR(50) PRIMARY KEY,"
                   + "password VARCHAR(255) NOT NULL,"
                   + "role VARCHAR(50) NOT NULL"
                   + ")";
        // Menggunakan Statement biasa karena query ini tidak membutuhkan input parameter dinamis
        try (Statement st = conn.createStatement()) {
            st.execute(sql); // Mengeksekusi perintah pembuatan tabel

            // Mengecek apakah tabel users masih kosong
            String checkSql = "SELECT COUNT(*) FROM users";
            try (ResultSet rs = st.executeQuery(checkSql)) {
                // Jika hasil hitungannya 0 (kosong), maka buatkan 1 akun admin default
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertSql = "INSERT INTO users (username, password, role) VALUES ('admin', 'admin', 'administrator')";
                    st.executeUpdate(insertSql); // Menyimpan akun admin default ke database
                }
            }
        } catch (SQLException e) {
            System.out.println("Error creating users table: " + e.getMessage());
        }
    }
    
    // Method untuk mendaftarkan user baru
    public boolean registerUser(String username, String password, String role) {
        if (conn == null) return false;

        // Mengecek apakah username sudah dipakai menggunakan method di bawah
        if (isUsernameExists(username)) {
            return false; // Jika sudah ada, batalkan registrasi
        }

        // Query SQL untuk memasukkan data. Tanda '?' digunakan untuk keamanan (mencegah SQL Injection)
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        // PreparedStatement digunakan untuk mengisi tanda '?' dengan data yang sebenarnya
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); // Mengisi '?' pertama dengan username
            ps.setString(2, password); // Mengisi '?' kedua dengan password
            ps.setString(3, role);     // Mengisi '?' ketiga dengan role
            ps.executeUpdate();        // Mengeksekusi perintah INSERT ke database
            return true;               // Mengembalikan nilai true jika berhasil
        } catch (SQLException e) {
            System.out.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    // Method untuk mengecek apakah username tertentu sudah terdaftar
    public boolean isUsernameExists(String username) {
        if (conn == null) return false;
        // Query untuk menghitung jumlah baris yang memiliki username sesuai input
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                // Jika hasilnya lebih dari 0, berarti username sudah terpakai
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error checking username: " + e.getMessage());
            return false;
        }
    }

    // Method untuk memvalidasi proses Login
    public boolean validateLogin(String username, String password) {
        // Jika database mati, berikan akses darurat (hardcode) hanya untuk admin/admin
        if (conn == null) {
            return "admin".equals(username) && "admin".equals(password);
        }
        // Query untuk mencari user yang username DAN password-nya cocok
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // rs.next() bernilai true jika data ditemukan (login berhasil)
            }
        } catch (SQLException e) {
            System.out.println("Error validating login: " + e.getMessage());
            return "admin".equals(username) && "admin".equals(password);
        }
    }

    // Method untuk mengambil role/hak akses dari seorang user
    public String getUserRole(String username) {
        if (conn == null) return null;
        String sql = "SELECT role FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                // Jika user ditemukan, ambil teks yang ada di kolom 'role'
                if (rs.next()) return rs.getString("role");
            }
        } catch (SQLException e) {
            System.out.println("Error getting user role: " + e.getMessage());
        }
        return null;
    }
}