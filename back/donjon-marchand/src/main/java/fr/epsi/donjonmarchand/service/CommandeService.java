package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.CommandeRepository;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import fr.epsi.donjonmarchand.service.dto.creation.LigneCommandeCreationDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CommandeService implements CommandeServiceInterface {

    private final CommandeRepository commandeRepository;
    private final ObjetRepository objetRepository;
    private final UtilisateurRepository utilisateurRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           ObjetRepository objetRepository,
                           UtilisateurRepository utilisateurRepository) {
        this.commandeRepository = commandeRepository;
        this.objetRepository = objetRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<CommandeDto> getAll(String username, boolean admin) {
        List<Commande> commandes = admin
                ? commandeRepository.findAll()
                : commandeRepository.findByUtilisateurUsername(username);
        return commandes.stream().map(CommandeDto::of).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<CommandeDto> getById(Long id, String username, boolean admin) {
        return commandeRepository.findById(id)
                .filter(c -> admin || c.getUtilisateur().getUsername().equals(username))
                .map(CommandeDto::of);
    }

    @Transactional
    @Override
    public CommandeDto create(CommandeCreationDto dto, String username) {
        if (dto.lignes() == null || dto.lignes().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une commande doit contenir au moins une ligne");
        }

        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Commande commande = new Commande(); // id null, statut EN_ATTENTE par défaut
        commande.setUtilisateur(utilisateur);

        for (LigneCommandeCreationDto l : dto.lignes()) {
            if (l == null || l.objetId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chaque ligne doit référencer un objet");
            }
            if (l.quantite() == null || l.quantite() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être positive");
            }
            Objet objet = objetRepository.findById(l.objetId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Objet introuvable : " + l.objetId()));

            LigneCommande ligne = new LigneCommande();
            ligne.setObjet(objet);
            ligne.setQuantite(l.quantite());
            ligne.setCommande(commande);
            commande.getLigneCommande().add(ligne);
        }

        return CommandeDto.of(commandeRepository.save(commande));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        commandeRepository.deleteById(id);
    }

    @Transactional
    @Override
    public CommandeDto updateStatut(Long id, Statut statut) {
        if (statut == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le statut est obligatoire");
        }
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable : " + id));

        commande.setStatut(statut); // enregistré automatiquement à la fin de la transaction
        return CommandeDto.of(commande);
    }
}