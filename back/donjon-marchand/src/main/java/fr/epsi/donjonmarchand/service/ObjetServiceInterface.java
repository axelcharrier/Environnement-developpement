package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ObjetServiceInterface {
    List<ObjetDto> getAll();
    Optional<ObjetDto> getById(Long id);
    ObjetDto create(Objet objet);
    void delete(Long id);
}
