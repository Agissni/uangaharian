package uangharian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories("repository")
public class UangharianApplication {
    public static void main(String[] args) {
        SpringApplication.run(UangharianApplication.class, args);
    }
}