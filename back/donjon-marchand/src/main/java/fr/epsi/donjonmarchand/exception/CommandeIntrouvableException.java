package fr.epsi.donjonmarchand.exception;

public class CommandeIntrouvableException extends RessourceIntrouvableException {

    public CommandeIntrouvableException(Long id) {
        super("Commande introuvable : " + id);
    }
}
