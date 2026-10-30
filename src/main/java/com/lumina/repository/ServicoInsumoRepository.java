package com.lumina.repository;

import com.lumina.model.ServicoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicoInsumoRepository extends JpaRepository<ServicoInsumo, Long> {
    List<ServicoInsumo> findByServicoId(Long servicoId);
}
