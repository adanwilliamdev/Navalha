package com.seubarbeiro.repository;

import com.seubarbeiro.model.Expediente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedienteRepository extends JpaRepository<Expediente, Long> {
    List<Expediente> findByProfissionalIdOrderByDiaSemana(Long profissionalId);
    void deleteByProfissionalId(Long profissionalId);
}
