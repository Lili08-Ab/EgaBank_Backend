package org.example.systeme_gestion_ega.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.systeme_gestion_ega.Enums.StatutCompte;
import org.example.systeme_gestion_ega.Enums.TypeCompte;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Compte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numCompte;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le type du compte est obligatoire")
    private TypeCompte typeCompte;
    private LocalDate dateCreation;
    @Enumerated(EnumType.STRING)
    private StatutCompte statut = StatutCompte.ACTIF;
    @Min(0)
    private Double solde = 0.0; // Initialisé à nul

    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties("comptes") // 👈 Empeche de charger les comptes du client en boucle
    private Client client;
}

