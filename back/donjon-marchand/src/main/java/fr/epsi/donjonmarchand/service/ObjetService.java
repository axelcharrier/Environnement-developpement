package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.service.dto.creation.ObjetCreationDto;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ObjetService implements ObjetServiceInterface {

    private final ObjetRepository objetRepository;

    ObjetService( ObjetRepository objetRepository ){
        this.objetRepository = objetRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ObjetDto> getAll() {
        return objetRepository.findAll().stream().map(ObjetDto::of).toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<ObjetDto> getById(Long id) {
        return objetRepository.findById(id).map(ObjetDto::of);
    }

    @Transactional
    @Override
    public ObjetDto create(ObjetCreationDto dto) {
        Objet objet = new Objet();
        objet.setNom(dto.nom());
        objet.setPrix(dto.prix());
        return ObjetDto.of(objetRepository.save(objet));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        objetRepository.deleteById(id);
    }
}
