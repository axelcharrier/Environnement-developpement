package fr.epsi.donjonmarchand.security;

import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtilisateurDetailsServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private UtilisateurDetailsService utilisateurDetailsService;

    @Test
    void loadUserByUsername_construitUserDetailsAvecRolePrefixe() {
        when(utilisateurRepository.findByUsername("gandalf"))
                .thenReturn(Optional.of(new Utilisateur("gandalf", "HASH", Role.ADMIN)));

        UserDetails details = utilisateurDetailsService.loadUserByUsername("gandalf");

        assertThat(details.getUsername()).isEqualTo("gandalf");
        assertThat(details.getPassword()).isEqualTo("HASH");
        assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_leveExceptionSiIntrouvable() {
        when(utilisateurRepository.findByUsername("inconnu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> utilisateurDetailsService.loadUserByUsername("inconnu"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
