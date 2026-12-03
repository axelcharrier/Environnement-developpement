package fr.epsi.donjonmarchand.config;

import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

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

    // Catalogue vide (premier démarrage) : on ajoute quelques objets pour pouvoir tester tout de suite
    @Bean
    CommandLineRunner initObjets(ObjetRepository objetRepository) {
        return args -> {
            if (objetRepository.count() == 0) {
                objetRepository.saveAll(List.of(
                        objet("Épée enchantée", 120),
                        objet("Bouclier runique", 80),
                        objet("Potion de soin", 15),
                        objet("Amulette de protection", 150),
                        objet("Parchemin de téléportation", 60)));
            }
        };
    }

    private static Objet objet(String nom, int prix) {
        Objet objet = new Objet();
        objet.setNom(nom);
        objet.setPrix(prix);
        return objet;
    }
}