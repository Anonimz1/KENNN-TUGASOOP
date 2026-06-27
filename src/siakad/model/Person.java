package siakad.model;

public class Person {
    // Variabel menggunakan 'protected' BUKAN 'private'. 
    // 'protected' artinya variabel ini tertutup dari luar, tapi BOLEH diakses secara langsung 
    // oleh kelas-kelas anak (subclass) yang mewarisinya (menggunakan kata kunci 'extends').
    protected String idCard;
    protected String name;

    // Constructor dasar untuk semua tipe orang (Person)
    public Person(String idCard, String name) {
        this.idCard = idCard;
        this.name = name;
    }
}