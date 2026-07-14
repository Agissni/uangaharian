package uangharian.model;

import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "user_profile")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String nama;
    
    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "total_budget")
    private int totalBudget;

    @Column(name = "target_hari")
    private int targetHari;
    
    @Column(name = "tanggal_mulai")
    private String tanggalMulai;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Pengeluaran> pengeluaran;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Kategori> kategori;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getTotalBudget() {
        return totalBudget;
    }

    public void setTotalBudget(int totalBudget) {
        this.totalBudget = totalBudget;
    }

    public int getTargetHari() {
        return targetHari;
    }

    public void setTargetHari(int targetHari) {
        this.targetHari = targetHari;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public List<Pengeluaran> getPengeluaran() {
        return pengeluaran;
    }

    public List<Kategori> getKategori() {
        return kategori;
    }

    public void setKategori(List<Kategori> kategori) {
        this.kategori = kategori;
    }
}