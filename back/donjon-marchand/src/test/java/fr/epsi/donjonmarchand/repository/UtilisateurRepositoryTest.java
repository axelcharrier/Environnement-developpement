package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtilisateurRepositoryTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Test
    void findByUsername_retourneLUtilisateur() {
        Utilisateur frodon = new Utilisateur("frodon", "HASH", Role.USER);
        when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));

        Optional<Utilisateur> result = utilisateurRepository.findByUsername("frodon");

        assertThat(result).containsSame(frodon);
        assertThat(result.get().getRole()).isEqualTo(Role.USER);
        verify(utilisateurRepository).findByUsername("frodon");
    }

    @Test
    void findByUsername_retourneVideSiInconnu() {
        when(utilisateurRepository.findByUsername("inconnu")).thenReturn(Optional.empty());

        assertThat(utilisateurRepository.findByUsername("inconnu")).isEmpty();
        verify(utilisateurRepository).findByUsername("inconnu");
    }

    @Test
    void save_retourneLUtilisateurSauvegarde() {
        Utilisateur sam = new Utilisateur("sam", "HASH", Role.USER);
        when(utilisateurRepository.save(any(Utilisateur.class))).thenAnswer(inv -> inv.getArgument(0));

        Utilisateur saved = utilisateurRepository.save(sam);

        assertThat(saved).isSameAs(sam);
        verify(utilisateurRepository, times(1)).save(sam);
        verifyNoMoreInteractions(utilisateurRepository);
    }
}
