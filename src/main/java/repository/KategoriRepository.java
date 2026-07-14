package repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import uangharian.model.Kategori;
import uangharian.model.UserProfile;

public interface KategoriRepository extends JpaRepository<Kategori, Long> {

    List<Kategori> findByUser(UserProfile user);

    @Modifying
    @Transactional
    void deleteByUser(UserProfile user);

}