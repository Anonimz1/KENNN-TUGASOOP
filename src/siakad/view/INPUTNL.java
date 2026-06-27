package siakad.view;

import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import siakad.model.*;
import siakad.controller.KrsController;

public class INPUTNL extends javax.swing.JFrame {

    // Instansiasi controller untuk menghubungkan View ini dengan logika bisnis/database KRS
    private KrsController krsController = new KrsController();

    // Penampung data list objek yang dikirim dari form/dashboard sebelumnya
    private ArrayList<Student> listStudent;
    private ArrayList<Course> listCourse;
    private ArrayList<Lecturer> listLecturer;
    
    // Model untuk mengatur manipulasi data (baris/kolom) pada JTable
    private DefaultTableModel tableModel;

    /**
     * Konstruktor Utama dengan Parameter.
     * Digunakan untuk membuka form INPUTNL sambil membawa data mahasiswa, matakuliah, dan dosen
     * agar komponen ComboBox langsung terisi data yang valid.
     */
    public INPUTNL(ArrayList<Student> students, ArrayList<Course> courses, ArrayList<Lecturer> lecturers) {
        initComponents(); // Menginisialisasi komponen GUI (dibuat otomatis oleh NetBeans)
        tableModel = (DefaultTableModel) jTable2.getModel(); // Mengambil model dari jTable2
        this.listStudent = students;
        this.listCourse = courses;
        this.listLecturer = lecturers;
        populateFormComboBoxes(); // Mengisi data ke ComboBox Mahasiswa dan Matakuliah
        loadRiwayatKrs(); // Memuat data riwayat KRS dari database ke JTable
    }

    /**
     * Konstruktor Default (Tanpa Parameter).
     * Skenario cadangan jika form ini dibuka langsung tanpa kiriman data.
     * Membuat list baru yang kosong agar menghindari bug NullPointerException.
     */
    public INPUTNL() {
        initComponents();
        tableModel = (DefaultTableModel) jTable2.getModel();
        siakad.controller.MahasiswaController mc = new siakad.controller.MahasiswaController();
        siakad.controller.MatakuliahController mkc = new siakad.controller.MatakuliahController();
        siakad.controller.DosenController dc = new siakad.controller.DosenController();
        this.listStudent = new java.util.ArrayList<>(mc.getAllStudents());
        this.listCourse = new java.util.ArrayList<>(mkc.getAllCourses());
        this.listLecturer = new java.util.ArrayList<>(dc.getAllLecturers());
        populateFormComboBoxes();
        loadRiwayatKrs();
    }

    /**
     * Fungsi: loadRiwayatKrs
     * Penjelasan: Mengambil seluruh data KRS yang tersimpan di database melalui KrsController,
     * kemudian membersihkan tabel visual lama dan memasukkan data baru tersebut baris demi baris.
     */
    private void loadRiwayatKrs() {
        if (tableModel == null) return;
        tableModel.setRowCount(0); // Mengosongkan baris JTable sebelum diisi ulang (mencegah duplikasi visual)

        // Mengambil data dari controller berupa List dari Object array (siap dimasukkan ke baris tabel)
        java.util.List<Object[]> riwayat = krsController.getAllKrs();
        if (riwayat != null) {
            for (Object[] row : riwayat) {
                tableModel.addRow(row); // Menambahkan baris data ke JTable
            }
        }
    }

    /**
     * Fungsi: loadRiwayatKrsDatabase
     * Penjelasan: Fungsi pembantu (helper) yang memanggil loadRiwayatKrs() 
     * untuk menyederhanakan redundansi kode jika ada pemanggilan dari modul database eksternal.
     */
    private void loadRiwayatKrsDatabase() {
        loadRiwayatKrs(); 
    }

    /**
     * Fungsi: populateFormComboBoxes
     * Penjelasan: Memasukkan list objek Student dan Course ke dalam JComboBox masing-masing.
     * Menggunakan DefaultComboBoxModel agar ComboBox memegang objek utuh, bukan sekadar teks String.
     */
    private void populateFormComboBoxes() {
        // 1. Mengisi ComboBox Mahasiswa (jComboBox1)
        DefaultComboBoxModel mhsModel = new DefaultComboBoxModel();
        if (listStudent != null) {
            for (Student s : listStudent) {
                mhsModel.addElement(s); // Objek Student dimasukkan langsung
            }
        }
        jComboBox1.setModel((javax.swing.ComboBoxModel) mhsModel);
        jComboBox1.addActionListener(evt -> updateStudentDetails());

        // 2. Mengisi ComboBox Matakuliah (jComboBox2)
        DefaultComboBoxModel matkulModel = new DefaultComboBoxModel();
        if (listCourse != null) {
            for (Course c : listCourse) {
                matkulModel.addElement(c); // Objek Course dimasukkan langsung
            }
        }
        jComboBox2.setModel((javax.swing.ComboBoxModel) matkulModel);
        
        // 3. Mengisi ComboBox Dosen (jComboBox3)
        DefaultComboBoxModel dosenModel = new DefaultComboBoxModel();
        if (listLecturer != null) {
            for (Lecturer l : listLecturer) {
                dosenModel.addElement(l);
            }
        }
        jComboBox3.setModel((javax.swing.ComboBoxModel) dosenModel);
        
        // Perbarui detail mahasiswa, kode matakuliah & dosen pengampu secara otomatis di awal
        updateStudentDetails();
        updateCourseDetails();
    }

    /**
     * Fungsi: updateStudentDetails
     * Penjelasan: Dipicu setiap kali pengguna memilih mahasiswa yang berbeda.
     * Fungsi ini menampilkan NIM & Jurusan mahasiswa terpilih pada jLabel3.
     */
    private void updateStudentDetails() {
        Student selectedStudent = (Student) jComboBox1.getSelectedItem();
        if (selectedStudent != null) {
            jLabel3.setText("NIM & JUURUSAN : " + selectedStudent.getNim() + " " + selectedStudent.getJurusan());
        }
    }

    /**
     * Fungsi: updateCourseDetails
     * Penjelasan: Dipicu setiap kali pengguna memilih matakuliah yang berbeda.
     * Fungsi ini akan menampilkan Kode & SKS di JTextField, serta otomatis mencocokkan
     * dosen pengampu yang bertanggung jawab menggunakan logika pembagian indeks (modulo).
     */
    private void updateCourseDetails() {
        // Mendapatkan objek Course yang saat ini dipilih di jComboBox2
        Course selectedCourse = (Course) jComboBox2.getSelectedItem();
        if (selectedCourse != null) {
            // Set teks pada field Kode & SKS
            jTextField1.setText(selectedCourse.getCode() + " | " + selectedCourse.getSks() + " SKS");
            
            // Logika otomatisasi penentuan Dosen Pengampu
            if (listLecturer != null && !listLecturer.isEmpty()) {
                int index = jComboBox2.getSelectedIndex();
                // Modulo (%) digunakan agar jika jumlah matakuliah lebih banyak dari dosen, 
                // perulangan indeks dosen tidak out of bounds (kembali ke indeks awal).
                int lecturerIndex = index % listLecturer.size();
                if (jComboBox3.getItemCount() > lecturerIndex) {
                    jComboBox3.setSelectedIndex(lecturerIndex);
                }
            }
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton6 = new javax.swing.JButton();
        jTextField5 = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 51));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("MAIN MENU");

        jButton1.setText("DASHBOARD");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("INPUT NILAI");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("FORM MAHASISWA");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setText("FORM DOSEN");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jButton5.setText("FORM MATAKULIAH");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(82, 82, 82)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton5)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(104, 104, 104)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(97, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jButton1)
                .addGap(31, 31, 31)
                .addComponent(jButton2)
                .addGap(29, 29, 29)
                .addComponent(jButton3)
                .addGap(35, 35, 35)
                .addComponent(jButton4)
                .addGap(27, 27, 27)
                .addComponent(jButton5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel11.setText("INPUT NILAI");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        jLabel2.setText("NAMA : ");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("NIM & PRODI");

        jLabel4.setText("MATAKULIAH");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox2.addActionListener(this::jComboBox2ActionPerformed);

        jLabel5.setText("KODE & SKS");

        jLabel6.setText("NILAI");

        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        jLabel7.setText("SIKAP");

        jLabel8.setText("UTS");

        jLabel9.setText("UAS");

        jLabel10.setText("DOSEN");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox3.addActionListener(this::jComboBox3ActionPerformed);

        jButton6.setText("ADD");
        jButton6.addActionListener(this::jButton6ActionPerformed);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "NAMA", "NIM", "MATAKULIAH", "SKS", "NILAI", "DOSEN", "SEMESTER"
            }
        ));
        jScrollPane2.setViewportView(jTable2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(347, 347, 347)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jButton6))))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(60, 60, 60)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 545, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jTextField4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                        .addComponent(jLabel3)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addComponent(jLabel3)
                .addGap(7, 7, 7)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton6)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // Mengambil objek terpilih dari ComboBox
        Student mhs = (Student) jComboBox1.getSelectedItem();
        Course mk = (Course) jComboBox2.getSelectedItem();
        
        // Validasi awal memastikan data tidak kosong
        if (mhs == null || mk == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Silakan pilih Mahasiswa & Matakuliah!");
            return;
        }

        try {
            // Mengonversi input teks nilai ke tipe data Double
            double sikap = Double.parseDouble(jTextField2.getText().trim());
            double uts = Double.parseDouble(jTextField3.getText().trim());
            double uas = Double.parseDouble(jTextField4.getText().trim());

            // Validasi batasan nilai akademik
            if (sikap < 0 || sikap > 100 || uts < 0 || uts > 100 || uas < 0 || uas > 100) {
                javax.swing.JOptionPane.showMessageDialog(this, "Nilai harus berada di rentang 0 sampai 100!", "Input Tidak Valid", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Rumus Perhitungan Nilai Akhir: 20% Sikap + 40% UTS + 40% UAS
            double nilaiAkhir = (sikap * 0.2) + (uts * 0.4) + (uas * 0.4);
            
            // Konversi Nilai Akhir Angka menjadi Grade Huruf
            String grade;
            if (nilaiAkhir >= 85) grade = "A";
            else if (nilaiAkhir >= 75) grade = "B";
            else if (nilaiAkhir >= 60) grade = "C";
            else if (nilaiAkhir >= 45) grade = "D";
            else grade = "E";

            // Menampilkan hasil grade ke JTextField5
            jTextField5.setText(grade);
            
            // Mencari ID Dosen murni untuk kebutuhan Foreign Key Relasi Database
            String lecturerId = "-"; 
            if (jComboBox3.getSelectedItem() != null) {
                Lecturer selectedLecturer = (Lecturer) jComboBox3.getSelectedItem();
                lecturerId = selectedLecturer.getid(); 
            }
            
            // Mengirim data terstruktur ke Controller untuk di-INSERT ke MySQL
            boolean sukses = krsController.saveKrs(
                mhs.getNim(), 
                mk.getCode(), 
                lecturerId, 
                sikap, 
                uts, 
                uas, 
                nilaiAkhir, 
                grade
            );

            // Jika query insert database sukses dijalankan
            if (sukses) {
                javax.swing.JOptionPane.showMessageDialog(this, "Data KRS & Nilai Berhasil Disimpan ke MySQL!");
                loadRiwayatKrs(); // Memperbarui tampilan JTable secara real-time

                // Reset field input nilai agar bersih dan siap digunakan kembali
                jTextField2.setText("");
                jTextField3.setText("");
                jTextField4.setText("");
                jTextField5.setText("");
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan data ke database.");
            }

        } catch (NumberFormatException e) {
            // Menangkap error jika user memasukkan huruf atau membiarkan field nilai kosong
            javax.swing.JOptionPane.showMessageDialog(this, 
                    "Masukkan format angka yang valid pada nilai Sikap, UTS, dan UAS!\nJangan gunakan huruf atau membiarkannya kosong.", 
                    "Error Input", javax.swing.JOptionPane.ERROR_MESSAGE);
        }                                   
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        updateCourseDetails();
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        DASHBOARD mainDashboard = new DASHBOARD();
        mainDashboard.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        new FormMahasiswa().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        new FormDosen().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        new FormMatakuliah().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox3ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    // End of variables declaration//GEN-END:variables
}
