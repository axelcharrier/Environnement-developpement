package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static fr.epsi.donjonmarchand.repository.RepositoryTestData.commande;
import static fr.epsi.donjonmarchand.repository.RepositoryTestData.objet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LigneCommandeRepositoryTest {

    @Mock
    private LigneCommandeRepository ligneCommandeRepository;

    private final Utilisateur frodon = new Utilisateur("frodon", "HASH", Role.USER);
    private final Objet epee = objet(1L, "Épée", 100);

    @Test
    void findById_retourneLaLigne() {
        LigneCommande l = commande(1L, frodon, epee, 1).getLigneCommande().getFirst();
        when(ligneCommandeRepository.findById(10L)).thenReturn(Optional.of(l));

        assertThat(ligneCommandeRepository.findById(10L)).containsSame(l);
    }

    @Test
    void findAll_retourneToutesLesLignes() {
        List<LigneCommande> lignes = List.of(
                commande(1L, frodon, epee, 1).getLigneCommande().getFirst(),
                commande(2L, frodon, epee, 5).getLigneCommande().getFirst());
        when(ligneCommandeRepository.findAll()).thenReturn(lignes);

        assertThat(ligneCommandeRepository.findAll()).extracting(LigneCommande::getQuantite)
                .containsExactly(1, 5);
        verify(ligneCommandeRepository).findAll();
    }
}
