package com.lumina.repository;

import com.lumina.model.Cliente;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByNomeContainingIgnoreCaseOrTelefoneContaining(String nome, String telefone, Sort sort);
    long countByAtivoTrue();
}
