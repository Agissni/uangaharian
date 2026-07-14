package uangharian;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import repository.KategoriRepository;
import repository.ProfileRepository;
import uangharian.model.Kategori;
import uangharian.model.UserProfile;
import java.util.stream.StreamSupport; 

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired 
    private KategoriRepository katRepo;
    
    @Autowired
    private ProfileRepository profileRepo; 

    @Override
    public void run(String... args) throws Exception {
        if (katRepo.count() == 0) {
    
        	UserProfile user = StreamSupport.stream(profileRepo.findAll().spliterator(), false)
                    .findFirst()
                    .orElse(null);
            
            if (user != null) {
               
                Kategori k1 = new Kategori("Makanan");
                k1.setUser(user); 
                katRepo.save(k1);
                
                // ... ulangi untuk kategori lainnya
            }
        }
    }
}