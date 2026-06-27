package siakad.model;

public class Course {
    // Variabel privat penyusun entitas mata kuliah
    private String code;
    private String courseName;
    private int sks;
    private int semester;

    // Constructor untuk memasukkan data-data mata kuliah
    public Course(String code, String courseName, int sks, int semester) {
        this.code = code;
        this.courseName = courseName;
        this.sks = sks;
        this.semester = semester;
    }

    // Method toString agar jika objek ini dicetak di layar antarmuka (GUI), 
    // yang tampil adalah nama mata kuliahnya, bukan sekadar referensi objek di memori.
    @Override
    public String toString() {
        return this.courseName;
    }

    // Kumpulan Getter (hanya ada Getter di sini, tidak ada Setter. 
    // Artinya data Course bersifat *Read-Only* setelah objek diciptakan melalui Constructor)
    public String getCode() { return code; }
    public String getCourseName() { return courseName; }
    public int getSks() { return sks; }
    public int getSemester() { return semester; }
}