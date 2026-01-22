package org.example.systeme_gestion_ega.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
    private boolean enabled = true; // Par défaut, un nouvel utilisateur est actif

    //un seul role par utilisateur
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id") // Crée une colonne role_id dans la table users
    private RoleUser role;

}
