package fr.epsi.donjonmarchand.exception;

public class LigneCommandeIntrouvableException extends RessourceIntrouvableException {

    public LigneCommandeIntrouvableException(Long id) {
        super("Ligne introuvable : " + id);
    }
}
