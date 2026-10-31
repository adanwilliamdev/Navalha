package com.seubarbeiro.repository;

import com.seubarbeiro.model.Produto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByNomeContainingIgnoreCase(String nome, Sort sort);

    @Query("select p from Produto p where p.quantidadeEstoque <= p.estoqueMinimo order by p.nome")
    List<Produto> findAbaixoDoMinimo();
}
