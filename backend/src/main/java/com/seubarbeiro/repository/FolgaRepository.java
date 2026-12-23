package com.seubarbeiro.repository;

import com.seubarbeiro.model.Folga;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FolgaRepository extends JpaRepository<Folga, Long> {
    List<Folga> findByData(LocalDate data);
    List<Folga> findByDataGreaterThanEqualOrderByData(LocalDate data);
}
