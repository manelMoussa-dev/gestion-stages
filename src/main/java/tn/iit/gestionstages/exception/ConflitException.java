package tn.iit.gestionstages.exception;

// L'action est impossible dans l'état actuel des données (409 dans l'API)
public class ConflitException extends MetierException {

    public ConflitException(String message) {
        super(message);
    }
}
