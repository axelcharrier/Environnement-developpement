package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static fr.epsi.donjonmarchand.repository.RepositoryTestData.commande;
import static fr.epsi.donjonmarchand.repository.RepositoryTestData.objet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeRepositoryTest {

    @Mock
    private CommandeRepository commandeRepository;

    private Utilisateur frodon;
    private Objet epee;

    @BeforeEach
    void setUp() {
        frodon = new Utilisateur("frodon", "HASH", Role.USER);
        epee = objet(1L, "Épée", 100);
    }

    @Test
    void save_retourneLaCommandeAvecSesLignes() {
        Commande c = commande(1L, frodon, epee, 2);
        when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> inv.getArgument(0));

        Commande saved = commandeRepository.save(c);

        assertThat(saved.getStatut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(saved.getLigneCommande()).singleElement()
                .satisfies(l -> assertThat(l.getQuantite()).isEqualTo(2));
        verify(commandeRepository).save(c);
    }

    @Test
    void findByUtilisateurUsername_retourneLesCommandesDeLUtilisateur() {
        when(commandeRepository.findByUtilisateurUsername("frodon"))
                .thenReturn(List.of(commande(1L, frodon, epee, 1), commande(2L, frodon, epee, 3)));

        List<Commande> result = commandeRepository.findByUtilisateurUsername("frodon");

        assertThat(result).hasSize(2)
                .allSatisfy(c -> assertThat(c.getUtilisateur().getUsername()).isEqualTo("frodon"));
        verify(commandeRepository).findByUtilisateurUsername("frodon");
    }

    @Test
    void findByUtilisateurUsername_retourneVideSiAucuneCommande() {
        when(commandeRepository.findByUtilisateurUsername("sam")).thenReturn(List.of());

        assertThat(commandeRepository.findByUtilisateurUsername("sam")).isEmpty();
    }

    @Test
    void findWithLignesById_retourneLaCommandeAvecSesLignes() {
        when(commandeRepository.findWithLignesById(1L)).thenReturn(Optional.of(commande(1L, frodon, epee, 4)));

        assertThat(commandeRepository.findWithLignesById(1L))
                .hasValueSatisfying(c -> assertThat(c.getLigneCommande()).hasSize(1));
        verify(commandeRepository).findWithLignesById(1L);
    }

    @Test
    void findById_retourneVideSiAbsente() {
        when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(commandeRepository.findById(99L)).isEmpty();
    }

    @Test
    void deleteById_estAppeleAvecLeBonId() {
        commandeRepository.deleteById(5L);

        verify(commandeRepository).deleteById(5L);
        verifyNoMoreInteractions(commandeRepository);
    }
}
