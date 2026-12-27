package tn.iit.gestionstages.exception;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

// Traduit les erreurs des services en réponses JSON, au même format que ErreurRestController
@RestControllerAdvice(basePackages = "tn.iit.gestionstages.controller.rest")
public class MetierRestHandler {

    @ExceptionHandler(MetierException.class)
    public ResponseEntity<Map<String, String>> erreurMetier(MetierException ex) {
        HttpStatus statut = switch (ex) {
            case IntrouvableException e -> HttpStatus.NOT_FOUND;
            case ConflitException e -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(statut).body(Map.of("message", ex.getMessage()));
    }

    // Validation des entités dans les services (@Validated)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> erreurValidation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}
