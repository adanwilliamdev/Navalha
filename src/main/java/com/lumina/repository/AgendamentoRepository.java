package com.lumina.repository;

import com.lumina.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByDataHoraInicioBetweenOrderByDataHoraInicio(LocalDateTime inicio, LocalDateTime fim);

    long countByDataHoraInicioBetweenAndStatusNot(LocalDateTime inicio, LocalDateTime fim, String status);

    List<Agendamento> findByStatusAndDataHoraInicioBetween(String status, LocalDateTime inicio, LocalDateTime fim);

    List<Agendamento> findByLembreteEnviadoFalseAndStatusInAndDataHoraInicioBetween(
            List<String> status, LocalDateTime inicio, LocalDateTime fim);

    /** Conta atendimentos regulares (nao-encaixe) da profissional que se sobrepoem ao intervalo. */
    @Query("select count(a) from Agendamento a where a.profissional.id = :profissionalId "
            + "and a.status <> 'CANCELADO' and a.encaixe = false "
            + "and a.dataHoraInicio < :fim and a.dataHoraFim > :inicio and a.id <> :ignorarId")
    long contarConflitos(@Param("profissionalId") Long profissionalId,
                         @Param("inicio") LocalDateTime inicio,
                         @Param("fim") LocalDateTime fim,
                         @Param("ignorarId") Long ignorarId);
}
