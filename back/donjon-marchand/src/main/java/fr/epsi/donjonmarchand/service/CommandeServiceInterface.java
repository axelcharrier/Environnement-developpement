package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CommandeServiceInterface {
    void delete(Long id);
    CommandeDto updateStatut(Long id, Statut statut);
    List<CommandeDto> getAll(String username, boolean admin);
    Optional<CommandeDto> getById(Long id, String username, boolean admin);
    CommandeDto create(CommandeCreationDto dto, String username);
}
