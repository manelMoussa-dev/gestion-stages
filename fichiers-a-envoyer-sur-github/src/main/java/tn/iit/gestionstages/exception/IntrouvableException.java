package tn.iit.gestionstages.exception;

// L'élément demandé n'existe pas (404 dans l'API)
public class IntrouvableException extends MetierException {

    public IntrouvableException(String message) {
        super(message);
    }
}
