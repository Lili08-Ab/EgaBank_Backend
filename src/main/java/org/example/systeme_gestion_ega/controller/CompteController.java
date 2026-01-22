package org.example.systeme_gestion_ega.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Enums.TypeCompte;
import org.example.systeme_gestion_ega.Model.Compte;
import org.example.systeme_gestion_ega.Model.Transaction;
import org.example.systeme_gestion_ega.Service.CompteService;
import org.example.systeme_gestion_ega.Service.PdfService;
import org.example.systeme_gestion_ega.Service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "Gestion des comptes")
@RestController
@RequestMapping("/api/comptes")
@CrossOrigin(origins = "http://localhost:4200") // Permet à Angular de parler à Spring
@RequiredArgsConstructor
public class CompteController {

    private final CompteService compteService;
    private final PdfService pdfService; // Injection du service PDF
    private final TransactionService transactionService; // Injection pour l'historique

    @PostMapping("/ouvrir")
    @PreAuthorize("hasAuthority('GESTIONNAIRE')")
    public ResponseEntity<Compte> ouvrirCompte(@RequestParam String clientCode, @RequestParam TypeCompte type) {
        return ResponseEntity.ok(compteService.ouvrirCompte(clientCode, type));
    }

    @GetMapping // 👈 Cette méthode répondra à http://localhost:8080/api/comptes
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN', 'CAISSIERE')")
    public ResponseEntity<List<Compte>> listerTousLesComptes() {
        return ResponseEntity.ok(compteService.listerTout()); // Vérifie le nom de la méthode dans ton service
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN', 'CAISSIERE')")
    public ResponseEntity<Compte> chercherCompte(@PathVariable Long id) {
        return ResponseEntity.ok(compteService.trouverCompteParId(id));
    }

    // --- NOUVEL ENDPOINT : TÉLÉCHARGEMENT DU RELEVÉ ---
    @GetMapping("/{id}/releve")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN', 'CAISSIERE')")
    public void telechargerReleve(@PathVariable Long id, HttpServletResponse response) throws IOException {
        // 1. On récupère les données
        Compte compte = compteService.trouverCompteParId(id);
        List<Transaction> transactions = transactionService.obtenirhistorique(id);

        // 2. On prépare les headers HTTP pour un fichier PDF
        response.setContentType("application/pdf");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=releve_EGA_" + compte.getNumCompte() + ".pdf";
        response.setHeader(headerKey, headerValue);

        // 3. On génère le PDF dans le flux de réponse
        pdfService.genererReleve(response, compte, transactions);
    }

    @PutMapping("/{id}/desactiver")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN')")
    public ResponseEntity<?> desactiver(@PathVariable Long id) {
        try {
            String message = compteService.desactiverCompte(id);
            return ResponseEntity.ok(Map.of(
                    "statut", "OK",
                    "message", message
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "statut", "ERREUR",
                    "message", e.getMessage()
            ));
        }
    }
}