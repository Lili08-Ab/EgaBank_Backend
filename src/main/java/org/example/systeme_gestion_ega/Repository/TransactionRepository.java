package org.example.systeme_gestion_ega.Repository;

import org.example.systeme_gestion_ega.Model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // historique complet
    List<Transaction> findByCompteId(Long compteId);

    // récupérer l'historique pour un compte précis entre deux dates
    List<Transaction> findByCompteIdAndDateTransactionBetween(Long compteId, LocalDate dateDebut, LocalDate dateFin);
}
