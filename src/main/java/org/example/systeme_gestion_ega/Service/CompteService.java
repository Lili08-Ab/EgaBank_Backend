package org.example.systeme_gestion_ega.Service;

import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Enums.StatutCompte; // Import de l'Enum
import org.example.systeme_gestion_ega.Enums.TypeCompte;
import org.example.systeme_gestion_ega.Model.Client;
import org.example.systeme_gestion_ega.Model.Compte;
import org.example.systeme_gestion_ega.Repository.ClientRepository;
import org.example.systeme_gestion_ega.Repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import org.iban4j.CountryCode;
import org.iban4j.Iban;

@Service
@RequiredArgsConstructor
public class CompteService {

    private final CompteRepository compteRepository;
    private final ClientRepository clientRepository;

    /**
     * Logique de création de compte (Ouvrir)
     */
        public Compte ouvrirCompte(String clientCode, TypeCompte type) {
            Client client = clientRepository.findByCode(clientCode)
                    .orElseThrow(() -> new RuntimeException("Client non trouvé"));

            // On génère le numéro manuellement pour éviter le bug de la librairie
            String numCompteTogo = "TG53TG00906043" + String.format("%012d", (long) (Math.random() * 1000000000000L)) + "70";

            Compte nouveauCompte = Compte.builder()
                    .numCompte(numCompteTogo) // C'est une String, donc pas de validation bloquante
                    .typeCompte(type)
                    .dateCreation(LocalDate.now())
                    .solde(0.0)
                    .statut(StatutCompte.ACTIF)
                    .client(client)
                    .build();

            return compteRepository.save(nouveauCompte);
        }

    public Compte trouverCompteParId(Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aucun compte trouvé avec l'ID : " + id));
    }
    // À ajouter dans CompteService.java
    public java.util.List<Compte> listerTout() {
        return compteRepository.findAll();
    }

    public Compte modifierCompte(Long id, TypeCompte nouveauType) {
        Compte compte = trouverCompteParId(id);
        compte.setTypeCompte(nouveauType);
        return compteRepository.save(compte);
    }

    @Transactional
    public String desactiverCompte(Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));

        // CORRECTION ICI : On utilise le statut INACTIF de l'Enum
        compte.setStatut(StatutCompte.INACTIF);
        compteRepository.save(compte);

        return "Le compte " + compte.getNumCompte() + " a été désactivé (Statut: INACTIF).";
    }
}