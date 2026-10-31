package com.seubarbeiro.repository;

import com.seubarbeiro.model.FichaTecnica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {
    List<FichaTecnica> findByClienteIdOrderByIdDesc(Long clienteId);
}
