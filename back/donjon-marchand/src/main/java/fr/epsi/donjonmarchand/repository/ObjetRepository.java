package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Objet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObjetRepository extends JpaRepository<Objet, Long> {
    void deleteById(Long id);
}
