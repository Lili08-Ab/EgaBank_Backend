package org.example.systeme_gestion_ega.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Service.JwtService;
import org.example.systeme_gestion_ega.dto.LoginRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "Authentification")
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200") // Permet à Angular de parler à Spring
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService; // Injection du nouveau service

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        String token = jwtService.generateToken(auth);

        // On récupère l'utilisateur pour l'envoyer au front
        // Note : Adapte selon comment tu récupères le rôle dans ton UserDetails
        String role = auth.getAuthorities().iterator().next().getAuthority();

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", Map.of(
                "username", auth.getName(),
                "role", role.replace("ROLE_", "") // On simplifie pour Angular
        ));

        return response;
    }
}