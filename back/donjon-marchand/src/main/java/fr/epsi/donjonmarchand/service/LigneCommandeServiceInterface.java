package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;

import java.util.List;

public interface LigneCommandeServiceInterface {
    List<LigneCommandeDto> getAll();
    List<LigneCommandeDto> getByCommande(Long id);
    void delete(Long id);
}
