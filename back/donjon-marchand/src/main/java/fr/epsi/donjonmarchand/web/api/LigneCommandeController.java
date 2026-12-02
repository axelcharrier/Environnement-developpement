package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.service.LigneCommandeServiceInterface;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ligne-commande")
public class LigneCommandeController {
    private final LigneCommandeServiceInterface ligneCommandeServiceInterface;

    LigneCommandeController(LigneCommandeServiceInterface ligneCommandeServiceInterface){
        this.ligneCommandeServiceInterface = ligneCommandeServiceInterface;
    }

    @GetMapping
    List<LigneCommandeDto> getAll() {
        return ligneCommandeServiceInterface.getAll();
    }

    @GetMapping("/{id}")
    List<LigneCommandeDto> getByCommande(@PathVariable Long id){
        List<LigneCommandeDto> lignes = ligneCommandeServiceInterface.getByCommande(id);
        if (lignes.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cette commande n'a aucune ligne ou n'existe pas : " + id);
        }

        return lignes;
    }

    @DeleteMapping("/{id}/delete")
    void delete(@PathVariable Long id){
        ligneCommandeServiceInterface.delete(id);
    }
}
