package org.example.systeme_gestion_ega.Service;

import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.Client;
import org.example.systeme_gestion_ega.Repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public Client creerClient(Client client) {
        // 1. Vérification de l'email pour éviter l'erreur "Duplicate entry"
        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new RuntimeException("Erreur : L'adresse email '" + client.getEmail() + "' est déjà utilisée.");
        }

        // 2. GENERATION AUTOMATIQUE DU CODE (Ex: CLT-2026-A1B2)
        // On boucle au cas très rare où l'identifiant de 4 caractères existerait déjà
        String codeGenere;
        do {
            String annee = String.valueOf(Year.now().getValue());
            String identifiantUnique = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            codeGenere = "CLT-" + annee + "-" + identifiantUnique;
        } while (clientRepository.findByCode(codeGenere).isPresent());

        client.setCode(codeGenere);

        return clientRepository.save(client);
    }

    public List<Client> listerTousLesClients() {
        return clientRepository.findAll();
    }
    // Pour l'interface standard (Tableau des clients)
    public List<Client> listerClientsActifs() {
        return clientRepository.findByActiveTrue();
    }

    // Utilisé pour charger le client avant modification ou suppression
    public Client trouverParId(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client avec l'ID " + id + " non trouvé"));
    }

    // Recherche par CODE (ex: pour l'ouverture de compte)
    public Client trouverParCode(String code) {
        return clientRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Client avec le code " + code + " introuvable"));
    }

    // Recherche par NOM exact
    public List<Client> chercherParNom(String nom) {
        return clientRepository.findByNom(nom);
    }

    @Transactional
    public Client mettreAJourClient(Long id, Client clientDetails) {
        Client client = trouverParId(id);

        // 3. Vérification email lors de la mise à jour
        // Si l'email change, on vérifie qu'il n'est pas déjà pris par quelqu'un d'autre
        if (!client.getEmail().equals(clientDetails.getEmail()) &&
                clientRepository.findByEmail(clientDetails.getEmail()).isPresent()) {
            throw new RuntimeException("Erreur : Le nouvel email est déjà utilisé par un autre client.");
        }

        client.setNom(clientDetails.getNom());
        client.setPrenom(clientDetails.getPrenom());
        client.setAdresse(clientDetails.getAdresse());
        client.setTelephone(clientDetails.getTelephone());
        client.setEmail(clientDetails.getEmail());
        client.setNationalite(clientDetails.getNationalite());

        return clientRepository.save(client);
    }

//    @Transactional
//    public void effacerClient(Long id) {
//        if (!clientRepository.existsById(id)) {
//            throw new RuntimeException("Impossible de supprimer : client inexistant");
//        }
//        clientRepository.deleteById(id);
//    }

    public void effacerClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        client.setActive(false); // On désactive au lieu de supprimer
        clientRepository.save(client);
    }
}