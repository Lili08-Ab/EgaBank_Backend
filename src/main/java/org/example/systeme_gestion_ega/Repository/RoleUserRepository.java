package org.example.systeme_gestion_ega.Repository;

import org.example.systeme_gestion_ega.Enums.TypeRole;
import org.example.systeme_gestion_ega.Model.RoleUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleUserRepository extends JpaRepository<RoleUser, Long> {
    Optional<RoleUser> findByRoleName(TypeRole roleName);
}
