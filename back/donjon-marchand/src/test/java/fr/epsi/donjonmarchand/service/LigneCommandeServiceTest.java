package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.repository.LigneCommandeRepository;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LigneCommandeServiceTest {

    @Mock
    private LigneCommandeRepository ligneCommandeRepository;

    @InjectMocks
    private LigneCommandeService ligneCommandeService;

    private static Objet objet(Long id, String nom, int prix) {
        Objet o = new Objet();
        o.setId(id);
        o.setNom(nom);
        o.setPrix(prix);
        return o;
    }

    private static LigneCommande ligne(Long id, int quantite, Objet objet, Commande commande) {
        LigneCommande l = new LigneCommande();
        l.setId(id);
        l.setQuantite(quantite);
        l.setObjet(objet);
        l.setCommande(commande);
        return l;
    }

    @Test
    void getAll_retourneToutesLesLignesConverties() {
        Objet epee = objet(1L, "Épée", 100);
        when(ligneCommandeRepository.findAll()).thenReturn(List.of(ligne(5L, 2, epee, null)));

        List<LigneCommandeDto> result = ligneCommandeService.getAll();

        assertThat(result).containsExactly(new LigneCommandeDto(5L, 2, new ObjetDto(1L, "Épée", 100)));
    }

    @Test
    void delete_retireLaLigneDeSaCommande() {
        Commande commande = new Commande();
        LigneCommande l = ligne(4L, 1, objet(1L, "Épée", 100), commande);
        commande.getLigneCommande().add(l);
        when(ligneCommandeRepository.findById(4L)).thenReturn(Optional.of(l));

        ligneCommandeService.delete(4L);

        // la suppression passe par orphanRemoval, pas par un deleteById explicite
        assertThat(commande.getLigneCommande()).isEmpty();
        verify(ligneCommandeRepository, never()).deleteById(any());
        verify(ligneCommandeRepository, never()).delete(any());
    }

    @Test
    void delete_leveNotFoundSiLigneIntrouvable() {
        when(ligneCommandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ligneCommandeService.delete(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}
