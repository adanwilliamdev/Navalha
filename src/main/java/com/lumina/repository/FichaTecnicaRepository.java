package com.lumina.repository;

import com.lumina.model.FichaTecnica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {
    Optional<FichaTecnica> findByClienteId(Long clienteId);
}
