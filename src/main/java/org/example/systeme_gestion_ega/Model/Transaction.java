package org.example.systeme_gestion_ega.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.example.systeme_gestion_ega.Enums.TypeCompte;
import org.example.systeme_gestion_ega.Enums.TypeTransaction;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Positive(message = "Le montant doit être supérieur à zéro")
    @NotNull
    private Double montant;
    private LocalDate dateTransaction;

    @Enumerated(EnumType.STRING)
    private TypeTransaction typeTransaction;

    @ManyToOne
    @JoinColumn(name = "compte_id")
    private Compte compte;
}
