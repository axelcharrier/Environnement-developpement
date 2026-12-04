package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.exception.ConflitException;
import fr.epsi.donjonmarchand.exception.DonneesInvalidesException;
import fr.epsi.donjonmarchand.exception.NonAuthentifieException;
import fr.epsi.donjonmarchand.exception.RessourceIntrouvableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// Format des erreurs : { "status": 400, "message": "...", "erreurs": { "nom": "..." } }
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    public record Erreur(int status, String message, Map<String, String> erreurs) {}

    @ExceptionHandler(RessourceIntrouvableException.class)
    ResponseEntity<Erreur> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DonneesInvalidesException.class)
    ResponseEntity<Erreur> donneesRefusees(DonneesInvalidesException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(ConflitException.class)
    ResponseEntity<Erreur> conflit(ConflitException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(NonAuthentifieException.class)
    ResponseEntity<Erreur> nonAuthentifie(NonAuthentifieException e) {
        return reponse(HttpStatus.UNAUTHORIZED, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Erreur> donneesInvalides(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(champ -> erreurs.putIfAbsent(champ.getField(), champ.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, String.join(" ", erreurs.values()), erreurs);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Erreur> jsonIllisible() {
        return reponse(HttpStatus.BAD_REQUEST, "Les données envoyées sont invalides.", Map.of());
    }

    @ExceptionHandler(TypeMismatchException.class)
    ResponseEntity<Erreur> mauvaisType(TypeMismatchException e) {
        String message = e.getPropertyName() != null
                ? "La valeur de « " + e.getPropertyName() + " » est invalide."
                : messageParDefaut(HttpStatus.BAD_REQUEST);
        return reponse(HttpStatus.BAD_REQUEST, message, Map.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Erreur> autreErreur(Exception e) {
        if (e instanceof ErrorResponse erreurSpring && !erreurSpring.getStatusCode().is5xxServerError()) {
            return reponse(erreurSpring.getStatusCode(), messageParDefaut(erreurSpring.getStatusCode()), Map.of());
        }
        // Le détail reste dans les logs, jamais dans la réponse
        log.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, messageParDefaut(HttpStatus.INTERNAL_SERVER_ERROR), Map.of());
    }

    private static ResponseEntity<Erreur> reponse(HttpStatusCode statut, String message, Map<String, String> erreurs) {
        return ResponseEntity.status(statut).body(new Erreur(statut.value(), message, erreurs));
    }

    private static String messageParDefaut(HttpStatusCode statut) {
        return switch (statut.value()) {
            case 401 -> "Vous devez être connecté.";
            case 403 -> "Accès refusé.";
            case 404 -> "Ressource introuvable.";
            case 405 -> "Méthode non autorisée pour cette adresse.";
            case 415 -> "Format de données non pris en charge.";
            default -> statut.is5xxServerError() ? "Une erreur interne est survenue." : "La demande est invalide.";
        };
    }
}
