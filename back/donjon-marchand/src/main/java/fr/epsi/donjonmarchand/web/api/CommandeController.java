package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.service.CommandeServiceInterface;
import fr.epsi.donjonmarchand.service.LigneCommandeServiceInterface;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;
import fr.epsi.donjonmarchand.service.dto.StatutDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/commande")
public class CommandeController {
    private final CommandeServiceInterface commandeService;
    private final LigneCommandeServiceInterface ligneCommandeServiceInterface;

    CommandeController(CommandeServiceInterface commandeService, LigneCommandeServiceInterface ligneCommandeServiceInterface) {
        this.commandeService = commandeService;
        this.ligneCommandeServiceInterface = ligneCommandeServiceInterface;
    }

    @GetMapping
    List<CommandeDto> getAll(Authentication auth) {
        return commandeService.getAll(auth.getName(), estAdmin(auth));
    }

    @GetMapping("/{id}")
    CommandeDto getById(@PathVariable("id") Long id, Authentication auth) {
        return commandeService.getById(id, auth.getName(), estAdmin(auth))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CommandeDto creer(@Valid @RequestBody CommandeCreationDto dto, Authentication auth) {
        return commandeService.create(dto, auth.getName());
    }

    @DeleteMapping("/{id}/delete")
    void delete(@PathVariable Long id){
        commandeService.delete(id);
    }

    @PatchMapping("/{id}/update-statut")
    CommandeDto updateStatut(@PathVariable("id") Long id, @RequestBody StatutDto dto){
        return commandeService.updateStatut(id, dto.statut());
    }

    @GetMapping("/{id}/ligne")
    List<LigneCommandeDto> getLigneByCommandeId(@PathVariable("id") Long id, Authentication auth) {
        Optional<CommandeDto> commande = commandeService.getById(id, auth.getName(), estAdmin(auth));

        if (commande.isPresent()){
            return commande.get().lignes();
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id);
    }

    @GetMapping("/{id}/ligne/{idLigne}")
    LigneCommandeDto getSpecificLigneByCommandeId(@PathVariable("id") Long id, @PathVariable("idLigne") Long idLigne, Authentication auth) {
        Optional<CommandeDto> commande = commandeService.getById(id, auth.getName(), estAdmin(auth));

        if (commande.isPresent()) {
            return commande.get().lignes().stream()
                    .filter(l -> l.id().equals(idLigne))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ligne introuvable : " + idLigne));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id);
    }

    @DeleteMapping("{id}/ligne/{idLigne}/delete")
    void delete(@PathVariable("id") Long id, @PathVariable("idLigne") Long idLigne, Authentication auth){
        Optional<CommandeDto> commande = commandeService.getById(id, auth.getName(), estAdmin(auth));
        if (commande.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id);
        } else if (commande.get().lignes().size() < 2){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette ligne est la dernière de la commande, veuillez supprimer la commande complètement");
        } else {
            ligneCommandeServiceInterface.delete(idLigne);
        }
    }

    private boolean estAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
