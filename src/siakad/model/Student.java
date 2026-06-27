package siakad.model;

public class Student {
    // Variabel dibuat 'private' (Pengkapsulan/Encapsulation). 
    // Artinya data ini tidak bisa diubah sembarangan dari luar kelas ini secara langsung.
    private String nim;
    private String nama;
    private String jurusan;
    private String id;

    // Constructor: Fungsi yang pertama kali dipanggil saat kita membuat objek Student baru (contoh: new Student(...))
    // Parameter di dalam kurung adalah data yang dilempar dari Controller/DAO untuk mengisi cetakan ini
    public Student(String id, String nim, String nama, String jurusan) {
        this.id = id;           // 'this.id' merujuk ke variabel private di atas, 'id' merujuk ke parameter inputan
        this.nim = nim;
        this.nama = nama;
        this.jurusan = jurusan;
    }

    // --- GETTER & SETTER ---
    // Karena variabel di atas bersifat 'private', kita butuh method 'public' untuk mengambil (Get) dan mengubah (Set) datanya.
    
    public String getNim() { return nim; } // Method untuk mengambil data NIM
    public void setNim(String nim) { this.nim = nim; } // Method untuk mengubah data NIM
    
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    
    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
    
    public String getid() { return id; }
    public void setid(String id) { this.id = id; }

    // Override toString(): Mengganti cara Java menampilkan objek ini menjadi teks (String).
    // Sangat berguna ketika objek Student dimasukkan ke dalam elemen GUI seperti Dropdown/ComboBox, 
    // sehingga yang muncul di layar bukan kode acak memori, melainkan teks "NIM - Nama".
    @Override
    public String toString() {
        return nim + " - " + nama; 
    }
}