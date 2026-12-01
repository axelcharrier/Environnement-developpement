package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Commande;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommandeRepository extends JpaRepository<Commande, Long>
{
    @EntityGraph(attributePaths = "lignes")
    Optional<Commande> findWithLignesById(Long id);

    void deleteById(Long id);

    List<Commande> findByUtilisateurUsername(String username);
}
