package siakad.controller; // Menentukan lokasi folder/package dari file ini

import java.util.List; // Mengimpor library List untuk menampung kumpulan data data objek
import siakad.model.Student; // Mengimpor model Student (representasi data mahasiswa)
import siakad.dao.StudentDAO; // Mengimpor StudentDAO untuk manipulasi database tabel mahasiswa

public class MahasiswaController {
    // Menyiapkan variabel private untuk menghubungkan ke StudentDAO
    private StudentDAO studentDAO;

    // Constructor: Inisialisasi StudentDAO saat controller ini dipanggil
    public MahasiswaController() {
        this.studentDAO = new StudentDAO();
    }

    // Method menampilkan data mahasiswa dengan sistem Paging (Halaman) + Pencarian (Keyword)
    public List<Student> getStudentsPaging(String keyword, int limit, int offset) {
        // Meminta StudentDAO mengambil data dalam jumlah tertentu (limit) mulai dari urutan tertentu (offset)
        return studentDAO.ambilDataPaging(keyword, limit, offset);
    }

    // Method untuk mengambil SELURUH data mahasiswa tanpa terkecuali
    public List<Student> getAllStudents() {
        // Memanggil fungsi ambilSemuaData yang ada pada StudentDAO
        return studentDAO.ambilSemuaData();
    }

    // Method untuk menangani penambahan data mahasiswa baru
    public boolean addStudent(String id, String nim, String nama, String jurusan) {
        // Membungkus data inputan menjadi satu kesatuan objek model 'Student'
        Student s = new Student(id, nim, nama, jurusan);
        // Menyuruh StudentDAO untuk menyimpan objek student tersebut ke database
        return studentDAO.tambah(s);
    }

    // Method untuk menangani perubahan/pembaruan data mahasiswa yang sudah ada
    public boolean updateStudent(String id, String nim, String nama, String jurusan) {
        // Membungkus data baru ke dalam objek model 'Student'
        Student s = new Student(id, nim, nama, jurusan);
        // Menyuruh StudentDAO untuk memperbarui data di database berdasarkan ID/NIM-nya
        return studentDAO.ubah(s);
    }

    // Method untuk menghapus data mahasiswa berdasarkan nomor induknya (NIM)
    public boolean deleteStudent(String nim) {
        // Menyuruh StudentDAO untuk menghapus baris data mahasiswa yang memiliki NIM tersebut
        return studentDAO.hapus(nim);
    }
}