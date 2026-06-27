package siakad.controller; // Menentukan lokasi folder/package dari file ini

import java.util.List; // Mengimpor library List untuk menampung kumpulan objek mata kuliah
import siakad.model.Course; // Mengimpor model Course (representasi data mata kuliah)
import siakad.dao.MatakuliahDAO; // Mengimpor MatakuliahDAO untuk manipulasi tabel mata kuliah

public class MatakuliahController {
    // Menyiapkan variabel private untuk menghubungkan ke MatakuliahDAO
    private MatakuliahDAO matakuliahDAO;

    // Constructor: Membuat instance baru dari MatakuliahDAO saat controller dipanggil
    public MatakuliahController() {
        this.matakuliahDAO = new MatakuliahDAO();
    }

    // Method untuk mengambil daftar lengkap semua mata kuliah yang aktif
    public List<Course> getAllCourses() {
        // Meminta daftar mata kuliah dari kelas MatakuliahDAO
        return matakuliahDAO.ambilData();
    }

    // Method untuk menambahkan mata kuliah baru ke dalam database kurikulum
    public boolean addCourse(String code, String courseName, int sks, int semester) {
        // Menyatukan data kode, nama, jumlah sks, dan semester ke dalam objek model 'Course'
        Course c = new Course(code, courseName, sks, semester);
        // Mengirim objek tersebut ke MatakuliahDAO untuk disimpan ke database
        return matakuliahDAO.tambah(c);
    }

    // Method untuk mengubah detail mata kuliah yang sudah ada (misal nama atau bobot SKS berubah)
    public boolean updateCourse(String code, String courseName, int sks, int semester) {
        // Membungkus data baru ke dalam satu objek 'Course'
        Course c = new Course(code, courseName, sks, semester);
        // Memerintahkan MatakuliahDAO melakukan pembaharuan data berdasarkan kode mata kuliah
        return matakuliahDAO.ubah(c);
    }

    // Method untuk menghapus mata kuliah dari database menggunakan kode uniknya
    public boolean deleteCourse(String code) {
        // Menyuruh MatakuliahDAO melakukan penghapusan data mata kuliah berdasarkan parameter kode
        return matakuliahDAO.hapus(code);
    }
}