package repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import uangharian.model.Pengeluaran;
import uangharian.model.UserProfile;

public interface PengeluaranRepository extends JpaRepository<Pengeluaran, String> {

    List<Pengeluaran> findByUser(UserProfile user);

    List<Pengeluaran> findByUserAndTanggalStartingWith(UserProfile user, String bulan);

    @Modifying
    @Transactional
    void deleteByUser(UserProfile user);

}