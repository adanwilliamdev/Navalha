package com.seubarbeiro.repository;

import com.seubarbeiro.model.Cliente;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByNomeContainingIgnoreCaseOrTelefoneContaining(String nome, String telefone, Sort sort);
    long countByAtivoTrue();
    Optional<Cliente> findByUsuarioId(Long usuarioId);
}
