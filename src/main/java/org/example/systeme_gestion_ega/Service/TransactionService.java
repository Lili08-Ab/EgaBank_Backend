package org.example.systeme_gestion_ega.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Enums.StatutCompte;
import org.example.systeme_gestion_ega.Enums.TypeTransaction;
import org.example.systeme_gestion_ega.Model.Compte;
import org.example.systeme_gestion_ega.Model.Transaction;
import org.example.systeme_gestion_ega.Repository.CompteRepository;
import org.example.systeme_gestion_ega.Repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    public String verser(String numCompte, Double montant) {
        if (montant == null || montant <= 0) {
            throw new RuntimeException("Échoué : Le montant du versement doit être supérieur à zéro.");
        }

        Compte compte = compteRepository.findByNumCompte(numCompte)
                .orElseThrow(() -> new RuntimeException("Échoué : Compte introuvable : " + numCompte));

        // VÉRIFICATION AVEC ENUM
        if (compte.getStatut() != StatutCompte.ACTIF) {
            throw new RuntimeException("Échoué : Le compte " + numCompte + " n'est pas actif (Statut actuel : " + compte.getStatut() + ")");
        }

        compte.setSolde(compte.getSolde() + montant);
        compteRepository.save(compte);

        enregistrerTransaction(compte, montant, TypeTransaction.DEPOT);
        return "Réussi : Versement de " + montant + " effectué sur le compte " + numCompte;
    }

    public String retirer(String numCompte, Double montant) {
        if (montant == null || montant <= 0) {
            throw new RuntimeException("Échoué : Le montant du retrait doit être supérieur à zéro.");
        }

        Compte compte = compteRepository.findByNumCompte(numCompte)
                .orElseThrow(() -> new RuntimeException("Échoué : Compte introuvable : " + numCompte));

        // VÉRIFICATION AVEC ENUM
        if (compte.getStatut() != StatutCompte.ACTIF) {
            throw new RuntimeException("Échoué : Le compte " + numCompte + " n'est pas actif.");
        }

        if (compte.getSolde() < montant) {
            throw new RuntimeException("Échoué : Solde insuffisant (Disponible : " + compte.getSolde() + ")");
        }

        compte.setSolde(compte.getSolde() - montant);
        compteRepository.save(compte);

        enregistrerTransaction(compte, montant, TypeTransaction.RETRAIT);
        return "Réussi : Retrait de " + montant + " effectué sur le compte " + numCompte;
    }

    public String virement(String source, String dest, Double montant) {
        if (source.equals(dest)) {
            throw new RuntimeException("Échoué : Le compte source et destination ne peuvent pas être identiques.");
        }

        this.retirer(source, montant);
        this.verser(dest, montant);

        return "Réussi : Virement de " + montant + " effectué de " + source + " vers " + dest;
    }

    public List<Transaction> obtenirHistorique(Long compteId, LocalDate debut, LocalDate fin) {
        if (!compteRepository.existsById(compteId)) {
            throw new RuntimeException("Échoué : Le compte avec l'ID " + compteId + " n'existe pas.");
        }
        return transactionRepository.findByCompteIdAndDateTransactionBetween(compteId, debut, fin);
    }

    private void enregistrerTransaction(Compte compte, Double montant, TypeTransaction type) {
        Transaction transaction = Transaction.builder()
                .montant(montant)
                .dateTransaction(LocalDate.now())
                .typeTransaction(type)
                .compte(compte)
                .build();
        transactionRepository.save(transaction);
    }
    public List<Transaction> obtenirhistorique(Long compteId) {
        return transactionRepository.findByCompteId(compteId);
    }
}