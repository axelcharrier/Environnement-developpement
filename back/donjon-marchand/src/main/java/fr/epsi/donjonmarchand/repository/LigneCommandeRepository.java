package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
    List<LigneCommande> findByCommande(Long id);
}
