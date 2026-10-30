package com.lumina.repository;

import com.lumina.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNome(String nome);
    List<Cliente> findByAtivoTrueOrderByNome();
    long countByAtivoTrue();
}
