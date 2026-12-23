package com.seubarbeiro.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.seubarbeiro.model.Produto;
import org.springframework.data.domain.Sort;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByNomeContainingIgnoreCase(String nome, Sort sort);

    @Query("select p from Produto p where p.quantidadeEstoque <= p.estoqueMinimo order by p.nome")
    List<Produto> findAbaixoDoMinimo();

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Produto e where e.id = :id")
    java.util.Optional<Produto> travar(@Param("id") Long id);

    /** Baixa atômica: devolve 0 se o saldo não for suficiente. */
    @Modifying
    @Query("update Produto p set p.quantidadeEstoque = p.quantidadeEstoque - :q where p.id = :id and p.quantidadeEstoque >= :q")
    int debitar(@Param("id") Long id, @Param("q") java.math.BigDecimal q);
}
