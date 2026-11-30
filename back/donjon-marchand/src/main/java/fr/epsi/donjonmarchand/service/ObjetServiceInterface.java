package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.service.dto.creation.ObjetCreationDto;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;

import java.util.List;
import java.util.Optional;

public interface ObjetServiceInterface {
    List<ObjetDto> getAll();
    Optional<ObjetDto> getById(Long id);
    ObjetDto create(ObjetCreationDto objet);
    void delete(Long id);
}
