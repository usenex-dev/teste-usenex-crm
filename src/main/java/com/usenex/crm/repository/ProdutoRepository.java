package com.usenex.crm.repository;

import com.usenex.crm.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    @Query("SELECT p FROM Produto p LEFT JOIN FETCH p.fornecedor WHERE p.conta.id = :contaId ORDER BY p.nome ASC")
    List<Produto> findByContaIdComFornecedor(Long contaId);

    Optional<Produto> findByIdAndContaId(Long id, Long contaId);
    long countByContaId(Long contaId);

    @Query("SELECT COUNT(p) FROM Produto p WHERE p.conta.id = :contaId AND p.quantidade <= p.estoqueMinimo")
    long countEstoqueBaixo(Long contaId);
}
