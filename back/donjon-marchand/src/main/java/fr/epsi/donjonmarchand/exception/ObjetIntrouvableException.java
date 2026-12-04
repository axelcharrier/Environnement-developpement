package fr.epsi.donjonmarchand.exception;

public class ObjetIntrouvableException extends RessourceIntrouvableException {

    public ObjetIntrouvableException(Long id) {
        super("Objet introuvable : " + id);
    }
}
