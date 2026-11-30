package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CommandeServiceInterface {
    List<CommandeDto> getAll();
    CommandeDto create(Commande commande);
    Optional<CommandeDto> getById(Long id);
    void delete(Long id);
}
