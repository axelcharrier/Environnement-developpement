package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import fr.epsi.donjonmarchand.service.dto.SignupDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UtilisateurService utilisateurService;

    @Test
    void inscrire_sauvegardeUnUtilisateurAvecMotDePasseHasheEtRoleUser() {
        when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("anneau")).thenReturn("HASH");

        utilisateurService.inscrire(new SignupDto("frodon", "anneau"));

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(captor.capture());
        Utilisateur saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("frodon");
        assertThat(saved.getPassword()).isEqualTo("HASH");
        assertThat(saved.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void inscrire_leveConflictSiUsernameDejaPris() {
        when(utilisateurRepository.findByUsername("frodon"))
                .thenReturn(Optional.of(new Utilisateur("frodon", "x", Role.USER)));

        assertThatThrownBy(() -> utilisateurService.inscrire(new SignupDto("frodon", "anneau")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.CONFLICT));

        verify(utilisateurRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    static Stream<Arguments> identifiantsInvalides() {
        return Stream.of(
                Arguments.of(null, "pwd"),
                Arguments.of("", "pwd"),
                Arguments.of("   ", "pwd"),
                Arguments.of("user", null),
                Arguments.of("user", ""),
                Arguments.of("user", "  "));
    }

    @ParameterizedTest
    @MethodSource("identifiantsInvalides")
    void inscrire_leveBadRequestSiChampsManquants(String username, String password) {
        assertThatThrownBy(() -> utilisateurService.inscrire(new SignupDto(username, password)))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        verifyNoInteractions(utilisateurRepository, passwordEncoder);
    }
}
