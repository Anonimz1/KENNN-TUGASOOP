package siakad.model;

public class User {
    // Properti dasar sebuah akun pengguna. Dibuat private demi keamanan data (Encapsulation)
    private String username;
    private String password;
    private String role; // Role menentukan hak akses (misal: admin, dosen, mahasiswa)

    // Constructor untuk mengisi data awal saat objek User dibuat
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Kumpulan Getter untuk membaca isi data akun
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    // Kumpulan Setter jika sewaktu-waktu data akun perlu diubah (misal: fitur ganti password)
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
}