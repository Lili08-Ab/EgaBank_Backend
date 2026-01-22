package org.example.systeme_gestion_ega.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.User;
import org.example.systeme_gestion_ega.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Gestion des utilisateurs")
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200") // Permet à Angular de parler à Spring
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    //@PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(userService.listerTout());
    }

    @PostMapping("/creer")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ADMIN')")
    public ResponseEntity<User> create(@RequestBody User user) {
        return ResponseEntity.ok(userService.creer(user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')") // Seul l'admin peut modifier un agent
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User userDetails) {
        return ResponseEntity.ok(userService.modifier(id, userDetails));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        userService.desactiver(id);
        return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès"));
    }
}
