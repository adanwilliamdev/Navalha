package com.lumina.repository;

import com.lumina.model.FichaTecnica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {
    List<FichaTecnica> findByClienteIdOrderByIdDesc(Long clienteId);
}
