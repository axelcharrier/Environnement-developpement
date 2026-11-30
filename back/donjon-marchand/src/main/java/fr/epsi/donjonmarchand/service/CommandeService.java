package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.repository.CommandeRepository;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import fr.epsi.donjonmarchand.domain.Statut;

import java.util.List;
import java.util.Optional;

@Service
public class CommandeService implements CommandeServiceInterface {

    private final CommandeRepository commandeRepository;
    private final ObjetRepository objetRepository;

    public CommandeService(CommandeRepository commandeRepository, ObjetRepository objetRepository) {
        this.commandeRepository = commandeRepository;
        this.objetRepository = objetRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<CommandeDto> getAll() {
        return commandeRepository.findAll().stream().map(CommandeDto::of).toList();
    }

    @Transactional
    @Override
    public CommandeDto create(Commande commande) {
        if (commande.getLigneCommande() == null || commande.getLigneCommande().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une commande doit contenir au moins une ligne");
        }

        for (LigneCommande ligne : commande.getLigneCommande()) {
            if (ligne.getQuantite() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être positive");
            }
            if (ligne.getObjet() == null || ligne.getObjet().getId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chaque ligne doit référencer un objet");
            }
            Long idObjet = ligne.getObjet().getId();
            Objet objet = objetRepository.findById(idObjet)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objet introuvable : " + idObjet));

            ligne.setObjet(objet);       // le vrai objet chargé depuis la base
            ligne.setCommande(commande); // le lien retour qui remplit id_commande
        }

        commande.setId(null);                 // on force une création, pas une mise à jour
        commande.setStatut(Statut.EN_ATTENTE); // le client ne choisit pas le statut initial

        Commande sauvegardee = commandeRepository.save(commande);
        return CommandeDto.of(sauvegardee);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<CommandeDto> getById(Long id) { return commandeRepository.findById(id).map(CommandeDto::of); }

    @Transactional
    @Override
    public void delete(Long id) { commandeRepository.deleteById(id); }

}


