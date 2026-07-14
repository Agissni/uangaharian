package repository;

import org.springframework.data.repository.CrudRepository;
import uangharian.model.UserProfile;

public interface ProfileRepository extends CrudRepository<UserProfile, Integer> {

    UserProfile findByNama(String nama);

    UserProfile findByUsernameAndPassword(String username, String password);
    UserProfile findByUsername(String username);

}