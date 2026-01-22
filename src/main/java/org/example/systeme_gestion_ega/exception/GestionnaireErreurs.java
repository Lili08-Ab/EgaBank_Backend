package org.example.systeme_gestion_ega.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;

@ControllerAdvice
public class GestionnaireErreurs {

    // 1. Erreurs de validation (@NotBlank, @Email, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<DetailsErreur> handleValidation(MethodArgumentNotValidException ex) {
        // Récupère tous les messages d'erreur s'il y en a plusieurs
        String messages = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        DetailsErreur erreur = new DetailsErreur(
                LocalDateTime.now(),
                "Erreur de validation : " + messages,
                "Les données saisies sont incorrectes"
        );
        return new ResponseEntity<>(erreur, HttpStatus.BAD_REQUEST);
    }

    // 2. Erreurs de logique métier (RuntimeException lancées dans tes Services)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<DetailsErreur> handleBusinessExceptions(RuntimeException ex, WebRequest request) {
        DetailsErreur erreur = new DetailsErreur(
                LocalDateTime.now(),
                ex.getMessage(),
                request.getDescription(false)
        );
        return new ResponseEntity<>(erreur, HttpStatus.BAD_REQUEST);
    }

    // 3. Erreur 403 - Accès Refusé (Sécurité)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<DetailsErreur> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        DetailsErreur erreur = new DetailsErreur(
                LocalDateTime.now(),
                "Accès interdit : Vous n'avez pas les droits nécessaires.",
                request.getDescription(false)
        );
        return new ResponseEntity<>(erreur, HttpStatus.FORBIDDEN);
    }

    // 4. Erreur 500 - Toutes les autres erreurs non prévues
    @ExceptionHandler(Exception.class)
    public ResponseEntity<DetailsErreur> handleGlobalExceptions(Exception ex, WebRequest request) {
        DetailsErreur erreur = new DetailsErreur(
                LocalDateTime.now(),
                "Une erreur inattendue est survenue.",
                ex.getMessage()
        );
        return new ResponseEntity<>(erreur, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}