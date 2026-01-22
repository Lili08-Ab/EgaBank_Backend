package org.example.systeme_gestion_ega.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.Transaction;
import org.example.systeme_gestion_ega.Service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "Gestion des transactions")
@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:4200") // Permet à Angular de parler à Spring
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/verser")
    @PreAuthorize("hasAuthority('CAISSIERE')")
    public ResponseEntity<?> verser(@RequestParam String numCompte, @RequestParam Double montant) {
        try {
            String message = transactionService.verser(numCompte, montant);
            return ResponseEntity.ok(Map.of("statut", "REUSSI", "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("statut", "ECHOUE", "message", e.getMessage()));
        }
    }

    @PostMapping("/retirer")
    @PreAuthorize("hasAuthority('CAISSIERE')")
    public ResponseEntity<?> retirer(@RequestParam String numCompte, @RequestParam Double montant) {
        try {
            String message = transactionService.retirer(numCompte, montant);
            return ResponseEntity.ok(Map.of("statut", "REUSSI", "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("statut", "ECHOUE", "message", e.getMessage()));
        }
    }

    @PostMapping("/virement")
    @PreAuthorize("hasAnyAuthority('CAISSIERE', 'GESTIONNAIRE')")
    public ResponseEntity<?> virement(@RequestParam String source, @RequestParam String dest, @RequestParam Double montant) {
        try {
            String message = transactionService.virement(source, dest, montant);
            return ResponseEntity.ok(Map.of("statut", "REUSSI", "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("statut", "ECHOUE", "message", e.getMessage()));
        }
    }

    @GetMapping("/releve/{compteId}")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'CAISSIERE', 'ADMIN')")
    public ResponseEntity<?> getReleve(
            @PathVariable Long compteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        try {
            List<Transaction> historique = transactionService.obtenirHistorique(compteId, debut, fin);
            return ResponseEntity.ok(historique);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("statut", "ECHOUE", "message", e.getMessage()));
        }
    }
}