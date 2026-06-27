package siakad.model;

public class Lecturer {
    private String nidn;
    private String nama;
    private String bidang;
    private String id;
    public Lecturer(String id, String nidn, String nama, String bidang) {
        this.id = id;
        this.nidn = nidn;
        this.nama = nama;
        this.bidang = bidang;
    }

    public String getNidn() { return nidn; }
    public void setNidn(String nidn) { this.nidn = nidn; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getBidang() { return bidang; }
    public void setBidang(String bidang) { this.bidang = bidang; }
    public String getid() { return id; }
    public void setid(String id) { this.id = id; }
    @Override
    public String toString() {
        return nidn + " - " + nama;
    }
}