package siakad.controller; // Menentukan lokasi folder/package dari file ini

import java.util.List; // Mengimpor library List untuk struktur penampung kumpulan data
import siakad.model.Lecturer; // Mengimpor model Lecturer (representasi data dosen)
import siakad.dao.LecturerDAO; // Mengimpor LecturerDAO untuk memproses query database dosen

public class DosenController {
    // Menyiapkan variabel private untuk menghubungkan ke LecturerDAO
    private LecturerDAO lecturerDAO;

    // Constructor: Menginisialisasi objek LecturerDAO
    public DosenController() {
        this.lecturerDAO = new LecturerDAO();
    }

    // Method untuk mengambil seluruh daftar dosen yang terdaftar di database
    public List<Lecturer> getAllLecturers() {
        // Meminta data dari fungsi ambilData milik LecturerDAO
        return lecturerDAO.ambilData();
    }

    // Method untuk menambahkan data dosen baru ke dalam sistem
    public boolean addLecturer(String id, String nidn, String nama, String bidang) {
        // Menggabungkan parameter inputan ke dalam satu objek cetakan 'Lecturer'
        Lecturer l = new Lecturer(id, nidn, nama, bidang);
        // Memerintahkan LecturerDAO untuk menyisipkan data dosen tersebut ke tabel database
        return lecturerDAO.tambah(l);
    }

    // Method untuk memperbarui data dosen yang sudah tersimpan sebelumnya
    public boolean updateLecturer(String id, String nidn, String nama, String bidang) {
        // Membungkus data pembaruan ke dalam objek 'Lecturer'
        Lecturer l = new Lecturer(id, nidn, nama, bidang);
        // Memerintahkan LecturerDAO untuk mengeksekusi perintah SQL Update
        return lecturerDAO.ubah(l);
    }

    // Method untuk menghapus data dosen dari sistem berdasarkan nomor induknya (NIDN)
    public boolean deleteLecturer(String nidn) {
        // Menyuruh LecturerDAO menghapus data dosen yang NIDN-nya cocok
        return lecturerDAO.hapus(nidn);
    }
}