package com.seubarbeiro.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.seubarbeiro.model.Profissional;
import java.util.Optional;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    Optional<Profissional> findByUsuarioId(Long usuarioId);
    Optional<Profissional> findByUsuarioEmailIgnoreCase(String email);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Profissional e where e.id = :id")
    java.util.Optional<Profissional> travar(@Param("id") Long id);
}
