package org.example.systeme_gestion_ega.Repository;

import org.example.systeme_gestion_ega.Model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByActiveTrue();

    Optional<Client> findByEmail(String email);

    Optional<Client> findByCode(String code);

    // Recherche souple par nom (contenant la chaîne, sans casser la casse)
    List<Client> findByNom(String nom);
}