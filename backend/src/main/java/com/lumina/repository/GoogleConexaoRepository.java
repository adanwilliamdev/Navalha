package com.lumina.repository;

import com.lumina.model.GoogleConexao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GoogleConexaoRepository extends JpaRepository<GoogleConexao, Long> {
    Optional<GoogleConexao> findByProfissionalId(Long profissionalId);
}
