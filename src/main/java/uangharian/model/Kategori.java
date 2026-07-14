package uangharian.model;

import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "kategori")
public class Kategori {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_kategori", nullable = false)
    private String namaKategori;

    @ManyToOne
    @JoinColumn(name = "id_user")
    private UserProfile user;

    @OneToMany(mappedBy = "kategori", cascade = CascadeType.ALL)
    private List<Pengeluaran> pengeluaran;

    public Kategori() {
    }

    public Kategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public UserProfile getUser() {
        return user;
    }

    public void setUser(UserProfile user) {
        this.user = user;
    }

    public List<Pengeluaran> getPengeluaran() {
        return pengeluaran;
    }

    public void setPengeluaran(List<Pengeluaran> pengeluaran) {
        this.pengeluaran = pengeluaran;
    }
}