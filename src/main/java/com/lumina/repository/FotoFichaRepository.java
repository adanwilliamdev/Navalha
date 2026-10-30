package com.lumina.repository;

import com.lumina.model.FotoFicha;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FotoFichaRepository extends JpaRepository<FotoFicha, Long> {
    List<FotoFicha> findByFichaIdOrderByDataHoraDesc(Long fichaId);
}
