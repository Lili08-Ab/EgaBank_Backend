package org.example.systeme_gestion_ega;

import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.RoleUser;
import org.example.systeme_gestion_ega.Model.User;
import org.example.systeme_gestion_ega.Enums.TypeRole;
import org.example.systeme_gestion_ega.Repository.RoleUserRepository;
import org.example.systeme_gestion_ega.Repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleUserRepository roleUserRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // 1. Créer les rôles s'ils n'existent pas encore
        if (roleUserRepository.count() == 0) {
            roleUserRepository.save(new RoleUser(null, TypeRole.ADMIN));
            roleUserRepository.save(new RoleUser(null, TypeRole.CAISSIERE));
            roleUserRepository.save(new RoleUser(null, TypeRole.GESTIONNAIRE));
            System.out.println("Rôles initialisés !");
        }

        // 2. Créer un Gestionnaire de test
        if (userRepository.findByUsername("admin").isEmpty()) {
            RoleUser roleAdmin = roleUserRepository.findByRoleName(TypeRole.ADMIN).get();
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("1234"))
                    .role(roleAdmin)
                    .build();
            userRepository.save(admin);
        }
        if (userRepository.findByUsername("gestionnaire").isEmpty()) {
            RoleUser roleGestion = roleUserRepository.findByRoleName(TypeRole.GESTIONNAIRE).get();
            User gestionnaire = User.builder()
                    .username("gestionnaire")
                    .password(passwordEncoder.encode("1234"))
                    .role(roleGestion)
                    .build();
            userRepository.save(gestionnaire);
        }

        // 3. Créer une Caissière de test
        if (userRepository.findByUsername("caissiere1").isEmpty()) {
            RoleUser roleCaisse = roleUserRepository.findByRoleName(TypeRole.CAISSIERE).get();
            User caissiere = User.builder()
                    .username("caissiere1")
                    .password(passwordEncoder.encode("1234"))
                    .role(roleCaisse)
                    .build();
            userRepository.save(caissiere);
            System.out.println("Utilisateurs de test créés !");
        }
    }
}