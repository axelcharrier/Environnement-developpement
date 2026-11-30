package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.service.ObjetServiceInterface;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/objet")
public class ObjetController {

    private final ObjetServiceInterface objetServiceInterface;

    ObjetController(ObjetServiceInterface objetServiceInterface){
        this.objetServiceInterface = objetServiceInterface;
    }

    @GetMapping()
    List<ObjetDto> getAll(){
        return objetServiceInterface.getAll();
    }

    @GetMapping("/{id}")
    ObjetDto getById(Long id) {
        return objetServiceInterface.getById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Objet introuvable : " + id));
    }

    @PostMapping("/create")
    ObjetDto create(@RequestBody Objet objet){
        return objetServiceInterface.create(objet);
    }

    @DeleteMapping("/{id}/delete")
    void delete(@PathVariable Long id){
        objetServiceInterface.delete(id);
    }
}
