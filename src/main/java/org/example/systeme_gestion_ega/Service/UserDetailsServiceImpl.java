package org.example.systeme_gestion_ega.Service;

import lombok.RequiredArgsConstructor;
import org.example.systeme_gestion_ega.Model.User;
import org.example.systeme_gestion_ega.Repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + username));

        // Utilisation du constructeur complet pour gérer l'état du compte
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),      // <--- C'est ICI que la magie opère (enabled)
                true,                  // accountNonExpired (toujours vrai ici)
                true,                  // credentialsNonExpired (toujours vrai ici)
                true,                  // accountNonLocked (toujours vrai ici)
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole().getRoleName().name()))
        );
    }
}