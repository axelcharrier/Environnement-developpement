package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.service.dto.SignupDto;
import org.springframework.transaction.annotation.Transactional;

public interface UtilisateurServiceInterface {
    @Transactional
    void inscrire(SignupDto dto);
}
