package fr.epsi.donjonmarchand.config;

import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUtilisateurs(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (utilisateurRepository.findByUsername("admin").isEmpty()) {
                utilisateurRepository.save(new Utilisateur("admin", passwordEncoder.encode("admin"), Role.ADMIN));
            }
            if (utilisateurRepository.findByUsername("client").isEmpty()) {
                utilisateurRepository.save(new Utilisateur("client", passwordEncoder.encode("client"), Role.USER));
            }
        };
    }
}