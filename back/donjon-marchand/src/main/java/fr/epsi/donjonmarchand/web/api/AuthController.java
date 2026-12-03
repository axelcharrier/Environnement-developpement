package fr.epsi.donjonmarchand.controller;

import fr.epsi.donjonmarchand.service.UtilisateurServiceInterface;
import fr.epsi.donjonmarchand.service.dto.LoginDto;
import fr.epsi.donjonmarchand.service.dto.MeDto;
import fr.epsi.donjonmarchand.service.dto.SignupDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurServiceInterface utilisateurService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager, UtilisateurServiceInterface utilisateurSerice) {
        this.authenticationManager = authenticationManager;
        this.utilisateurService = utilisateurSerice;
    }

    @PostMapping("/login")
    MeDto login(@RequestBody LoginDto dto, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(dto.username(), dto.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects");
        }

        request.getSession();      // crée la session si elle n'existe pas
        request.changeSessionId(); // nouvel id de session : protège contre la fixation de session

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response); // enregistre la connexion en session

        return MeDto.of(auth);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        // invalide la session et vide le contexte de sécurité
        new SecurityContextLogoutHandler().logout(request, response, auth);
        // demande au navigateur de supprimer le cookie de session
        new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, auth);
    }

    @GetMapping("/me")
    MeDto me(Authentication auth) {
        return MeDto.of(auth);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    void signup(@RequestBody SignupDto dto) {
        utilisateurService.inscrire(dto);
    }
}