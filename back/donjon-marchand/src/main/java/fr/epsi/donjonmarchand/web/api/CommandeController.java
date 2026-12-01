package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.service.CommandeServiceInterface;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.StatutDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/commande")
public class CommandeController {
    private final CommandeServiceInterface commandeServiceInterface;

    CommandeController(CommandeServiceInterface commandeServiceInterface) {
        this.commandeServiceInterface = commandeServiceInterface;
    }

    @GetMapping
    List<CommandeDto> getAll() {
        return commandeServiceInterface.getAll();
    }

    @GetMapping("/{id}")
    CommandeDto getById(@PathVariable Long id) {
        return commandeServiceInterface.getById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }

    @PostMapping("/create")
    CommandeDto create(@RequestBody CommandeCreationDto commande){
        return commandeServiceInterface.create(commande);
    }

    @DeleteMapping("/{id}/delete")
    void delete(@PathVariable Long id){
        commandeServiceInterface.delete(id);
    }

    @PatchMapping("/{id}/update-statut")
    CommandeDto updateStatut(@PathVariable("id") Long id, @RequestBody StatutDto dto){
        return commandeServiceInterface.updateStatut(id, dto.statut());
    }
}
