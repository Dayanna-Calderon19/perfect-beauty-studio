package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.entity.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PerfilRepositorio extends JpaRepository<Perfil, Long> {
    Optional<Perfil> findByAuthUserId(UUID authUserId);
    Optional<Perfil> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
}
