package tn.iit.gestionstages.exception;

// Erreur métier dont le message peut être affiché à l'utilisateur
public abstract class MetierException extends RuntimeException {

    protected MetierException(String message) {
        super(message);
    }
}
