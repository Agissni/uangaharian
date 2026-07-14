package uangharian.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pengeluaran")
public class Pengeluaran {

    @Id
    @Column(name = "id_pengeluaran")
    private String idPengeluaran;

    private String tanggal;

    private int nominal;

    private String keterangan;

    @ManyToOne
    @JoinColumn(name = "id_kategori")
    private Kategori kategori;

    @ManyToOne
    @JoinColumn(name = "id_user")
    private UserProfile user;

    public String getIdPengeluaran() {
        return idPengeluaran;
    }

    public void setIdPengeluaran(String idPengeluaran) {
        this.idPengeluaran = idPengeluaran;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public int getNominal() {
        return nominal;
    }

    public void setNominal(int nominal) {
        this.nominal = nominal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public UserProfile getUser() {
        return user;
    }

    public void setUser(UserProfile user) {
        this.user = user;
    }
}