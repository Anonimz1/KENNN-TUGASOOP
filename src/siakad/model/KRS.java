package siakad.model;

public class KRS {
    // Menggunakan relasi objek (Composition). KRS menyimpan objek utuh dari 'Course', bukan cuma kodenya saja.
    private Course course;
    private double score; // Menyimpan nilai angka (misal 85.5)
    private String grade; // Menyimpan nilai huruf (misal "A")

    // Constructor: Saat KRS dibuat, kita hanya butuh objek mata kuliah dan nilai angkanya
    public KRS(Course course, double score) {
        this.course = course;
        this.score = score;
        // Nilai huruf (grade) tidak diinput manual, melainkan dihitung otomatis oleh method setGrade() di bawah
        this.grade = setGrade(); 
    }

    // Getter untuk mengambil data
    public Course getCourse() { return course; }
    public double getScore() { return score; }
    public String getGrade() { return grade; }

    // Method pembantu (helper) untuk mengonversi nilai angka menjadi huruf (A/B/C/D)
    // Diberi kata kunci 'final' agar method ini tidak bisa ditimpa (override) jika kelas KRS diturunkan (inherit) ke kelas lain
    public final String setGrade() {
        if (score >= 85) return "A";
        else if (score >= 75) return "B";
        else if (score >= 60) return "C";
        else return "D";
    }
}