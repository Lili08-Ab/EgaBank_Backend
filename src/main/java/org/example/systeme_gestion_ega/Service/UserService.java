package org.example.systeme_gestion_ega.Service;

import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Enums.TypeRole;
import org.example.systeme_gestion_ega.Model.RoleUser;
import org.example.systeme_gestion_ega.Model.User;
import org.example.systeme_gestion_ega.Repository.RoleUserRepository;
import org.example.systeme_gestion_ega.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleUserRepository roleUserRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> listerTout() {
        return userRepository.findAll();
    }

    public User creer(User user) {
        // 1. Vérification d'unicité
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà utilisé.");
        }

        // 2. Récupération du rôle existant en base (évite TransientObjectException)
        TypeRole typeEnvoye = user.getRole().getRoleName();
        RoleUser roleExistant = roleUserRepository.findByRoleName(typeEnvoye)
                .orElseThrow(() -> new RuntimeException("Erreur : Le rôle " + typeEnvoye + " n'existe pas."));

        // 3. Configuration de l'utilisateur
        user.setRole(roleExistant);
        user.setEnabled(true);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public User modifier(Long id, User userDetails) {
        // 1. On cherche l'utilisateur existant
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // 2. On met à jour les informations de base
        existingUser.setUsername(userDetails.getUsername());

        // 3. On met à jour le rôle (très important pour ton cas)
        if (userDetails.getRole() != null) {
            // On cherche le rôle en base pour éviter d'en créer un nouveau
            RoleUser role = roleUserRepository.findByRoleName(userDetails.getRole().getRoleName())
                    .orElseThrow(() -> new RuntimeException("Rôle non trouvé"));
            existingUser.setRole(role);
        }

        // 4. On enregistre les modifications
        return userRepository.save(existingUser);
    }

    public String desactiver(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setEnabled(false); // Désactivation au lieu de suppression physique
        userRepository.save(user);

        return "L'utilisateur " + user.getUsername() + " a été désactivé avec succès.";
    }
}