package siakad.controller; // Menentukan lokasi folder/package dari file ini

import siakad.dao.UserDAO; // Mengimpor kelas UserDAO untuk berinteraksi dengan tabel user di database

public class AuthController {
    // Menyiapkan variabel private untuk menampung objek UserDAO
    private UserDAO userDAO;

    // Constructor: otomatis berjalan saat objek AuthController dibuat
    public AuthController() {
        // Menginisialisasi/membuat objek baru dari UserDAO
        this.userDAO = new UserDAO();
    }

    // Method untuk menangani alur Login pengguna
    public boolean login(String username, String password) {
        // Validasi: Cek apakah input username atau password kosong/hanya berisi spasi
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false; // Jika kosong, login langsung digagalkan tanpa cek database
        }
        // Jika input valid, minta UserDAO untuk mencocokkan username & password ke database
        return userDAO.validateLogin(username.trim(), password);
    }

    // Method untuk menangani pendaftaran (Register) pengguna baru
    public boolean register(String username, String password, String role) {
        // Validasi: Memastikan semua kolom data (username, password, dan role) tidak boleh kosong
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || role == null || role.trim().isEmpty()) {
            return false; // Jika ada yang kosong, proses registrasi langsung digagalkan
        }
        // Jika data lengkap, minta UserDAO untuk memasukkan data user baru ke database
        return userDAO.registerUser(username.trim(), password, role.trim());
    }

    // Method untuk memeriksa apakah sebuah username sudah terpakai atau belum
    public boolean isUsernameExists(String username) {
        // Mendelegasikan pengecekan ketersediaan username ke UserDAO
        return userDAO.isUsernameExists(username);
    }

    // Method untuk mengambil hak akses (role) dari user yang sedang login (misal: admin/dosen/mahasiswa)
    public String getUserRole(String username) {
        // Meminta UserDAO mengambil data role berdasarkan username tertentu
        return userDAO.getUserRole(username);
    }
}