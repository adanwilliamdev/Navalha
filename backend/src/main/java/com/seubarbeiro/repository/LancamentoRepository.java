package com.seubarbeiro.repository;

import com.seubarbeiro.dto.ComissaoResumo;
import com.seubarbeiro.model.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    /** Guarda no histórico os lançamentos que o estorno vai apagar. */
    @org.springframework.data.jpa.repository.Modifying(flushAutomatically = true)
    @org.springframework.data.jpa.repository.Query(nativeQuery = true, value = """
            INSERT INTO estornos (agendamento_id, tipo, descricao, valor, data_lancamento, usuario)
            SELECT agendamento_id, tipo, descricao, valor, data, :usuario FROM lancamentos WHERE agendamento_id = :id
            """)
    void arquivarEstorno(@org.springframework.data.repository.query.Param("id") Long id,
                         @org.springframework.data.repository.query.Param("usuario") String usuario);

    void deleteByAgendamentoId(Long agendamentoId);


    List<Lancamento> findByDataBetweenOrderByDataDescIdDesc(LocalDate de, LocalDate ate);

    @Query("select coalesce(sum(l.valor), 0) from Lancamento l where l.tipo = :tipo and l.data between :de and :ate")
    BigDecimal somar(@Param("tipo") Lancamento.Tipo tipo, @Param("de") LocalDate de, @Param("ate") LocalDate ate);

    @Query("""
           select new com.seubarbeiro.dto.ComissaoResumo(l.profissional.id, l.profissional.nome, sum(l.valor))
           from Lancamento l
           where l.categoria = 'COMISSAO' and l.profissional is not null and l.data between :de and :ate
           group by l.profissional.id, l.profissional.nome
           order by l.profissional.nome
           """)
    List<ComissaoResumo> comissoesPorProfissional(@Param("de") LocalDate de, @Param("ate") LocalDate ate);
}
