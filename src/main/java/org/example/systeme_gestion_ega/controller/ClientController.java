package org.example.systeme_gestion_ega.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.Client;
import org.example.systeme_gestion_ega.Service.ClientService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Gestion clients")
@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "http://localhost:4200") // Permet à Angular de parler à Spring
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping("/ajouter")
    @PreAuthorize("hasAuthority('GESTIONNAIRE')")
    public Client ajouterClient(@Valid @RequestBody Client client) {
        return clientService.creerClient(client);
    }

    @GetMapping("/listetous")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN')")
    public List<Client> listerTous() {
        return clientService.listerTousLesClients();
    }

    @GetMapping("/actifs")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN')")
    public List<Client> getClientsActifs() {
        return clientService.listerClientsActifs();
    }


    // Recherche par CODE (Identifiant métier unique)
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN')")
    public Client chercherParCode(@PathVariable String code) {
        return clientService.trouverParCode(code);
    }

    // Recherche par NOM (Peut retourner plusieurs clients)
    @GetMapping("/recherche")
    @PreAuthorize("hasAnyAuthority('GESTIONNAIRE', 'ADMIN')")
    public List<Client> chercherParNom(@RequestParam String nom) {
        return clientService.chercherParNom(nom);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GESTIONNAIRE')")
    public Client modifierClient(@PathVariable Long id, @Valid @RequestBody Client clientDetails) {
        return clientService.mettreAJourClient(id, clientDetails);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public void supprimerClient(@PathVariable Long id) {
        clientService.effacerClient(id);
    }
}