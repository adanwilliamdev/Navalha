package com.lumina.repository;

import com.lumina.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findAllByOrderByNome();

    @Query("select p from Produto p where p.estoqueMinimo is not null and p.quantidadeEstoque <= p.estoqueMinimo order by p.nome")
    List<Produto> findEstoqueBaixo();
}
