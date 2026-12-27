package tn.iit.gestionstages.exception;

// Les données envoyées ne respectent pas une règle métier (400 dans l'API)
public class RegleMetierException extends MetierException {

    public RegleMetierException(String message) {
        super(message);
    }
}
