package org.example.systeme_gestion_ega.Repository;

import org.example.systeme_gestion_ega.Model.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompteRepository extends JpaRepository<Compte, Long> {

    Optional<Compte> findByNumCompte(String numCompte);
}
