package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CommandeServiceInterface {
    List<CommandeDto> getAll();
    CommandeDto create(CommandeCreationDto dto);
    Optional<CommandeDto> getById(Long id);
    void delete(Long id);
    CommandeDto updateStatut(Long id, Statut statut);
}
