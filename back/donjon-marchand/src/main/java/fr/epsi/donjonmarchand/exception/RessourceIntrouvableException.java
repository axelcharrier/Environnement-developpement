package fr.epsi.donjonmarchand.exception;

public abstract class RessourceIntrouvableException extends RuntimeException {

    protected RessourceIntrouvableException(String message) {
        super(message);
    }
}
