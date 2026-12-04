package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.exception.LigneCommandeIntrouvableException;
import fr.epsi.donjonmarchand.repository.LigneCommandeRepository;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LigneCommandeService implements LigneCommandeServiceInterface {

    private final LigneCommandeRepository ligneCommandeRepository;

    LigneCommandeService(LigneCommandeRepository ligneCommandeRepository) {
        this.ligneCommandeRepository = ligneCommandeRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<LigneCommandeDto> getAll() {
        return ligneCommandeRepository.findAll().stream().map(LigneCommandeDto::of).toList();
    }

    @Transactional
    @Override
    public void delete(Long id){
        LigneCommande ligne = ligneCommandeRepository.findById(id)
                .orElseThrow(() -> new LigneCommandeIntrouvableException(id));

        ligne.getCommande().getLigneCommande().remove(ligne);
    }
}