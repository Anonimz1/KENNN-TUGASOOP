package siakad.controller; // Menentukan lokasi folder/package dari file ini

import java.util.List; // Mengimpor library List untuk menampung baris data transaksi
import siakad.dao.KrsDAO; // Mengimpor KrsDAO untuk berinteraksi dengan tabel KRS/nilai di database

public class KrsController {
    // Menyiapkan variabel private untuk menghubungkan ke KrsDAO
    private KrsDAO krsDAO;

    // Constructor: Menginisialisasi objek KrsDAO saat controller dibuat
    public KrsController() {
        this.krsDAO = new KrsDAO();
    }

    // Method untuk menampilkan semua data rekaman KRS yang ada di sistem
    // Menggunakan List<Object[]> karena datanya merupakan gabungan/relasi (JOIN) dari beberapa tabel berbeda
    public List<Object[]> getAllKrs() {
        // Meminta data rekapitulasi KRS gabungan dari KrsDAO
        return krsDAO.ambilSemuaKrs();
    }

    // Method untuk menyimpan data transaksi pengambilan mata kuliah beserta seluruh komponen nilainya
    public boolean saveKrs(String nim, String courseCode, String lecturerId, double sikap, double uts, double uas, double akhir, String grade) {
        // Mengirimkan seluruh parameter data akademik ini ke KrsDAO untuk diproses dan disimpan ke database
        return krsDAO.simpanKrs(nim, courseCode, lecturerId, sikap, uts, uas, akhir, grade);
    }
}