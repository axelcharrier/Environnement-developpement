package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import fr.epsi.donjonmarchand.service.dto.SignupDto;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UtilisateurService implements UtilisateurServiceInterface {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public void inscrire(SignupDto dto) {
        if (dto.username() == null || dto.username().isBlank()
                || dto.password() == null || dto.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant et mot de passe obligatoires");
        }
        if (utilisateurRepository.findByUsername(dto.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet identifiant est déjà utilisé");
        }
        utilisateurRepository.save(new Utilisateur(
                dto.username(),
                passwordEncoder.encode(dto.password()), // hashé avant d'aller en base
                Role.USER));                            // jamais ADMIN à l'inscription
    }
}