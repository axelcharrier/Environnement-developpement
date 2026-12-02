package fr.epsi.donjonmarchand.security;

import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Utilisateur u = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole().name()) // devient l'autorité ROLE_ADMIN ou ROLE_USER
                .build();
    }
}