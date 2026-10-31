package com.lumina.repository;

import com.lumina.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    Optional<Profissional> findByUsuarioId(Long usuarioId);
    Optional<Profissional> findByUsuarioEmailIgnoreCase(String email);
}
