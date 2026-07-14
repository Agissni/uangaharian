package repository;

import org.springframework.data.jpa.repository.JpaRepository;

import uangharian.model.Login;

public interface LoginRepository extends JpaRepository<Login, Integer> {

    Login findByUsernameAndPassword(String username, String password);

}