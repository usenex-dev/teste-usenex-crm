package com.usenex.crm.repository;

import com.usenex.crm.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    @Query("SELECT v FROM Venda v " +
            "JOIN FETCH v.conta " +
            "LEFT JOIN FETCH v.cliente " +
            "LEFT JOIN FETCH v.funcionario " +
            "LEFT JOIN FETCH v.autorizadoPor " +
            "WHERE v.conta.id = :contaId " +
            "ORDER BY v.dataHora DESC")
    List<Venda> findByContaIdOrderByDataHoraDesc(Long contaId);

    @Query("SELECT v FROM Venda v " +
            "JOIN FETCH v.conta " +
            "LEFT JOIN FETCH v.cliente " +
            "LEFT JOIN FETCH v.funcionario " +
            "LEFT JOIN FETCH v.autorizadoPor " +
            "LEFT JOIN FETCH v.itens i " +
            "LEFT JOIN FETCH i.produto " +
            "LEFT JOIN FETCH i.servico " +
            "WHERE v.id = :id AND v.conta.id = :contaId")
    Optional<Venda> findByIdAndContaIdComItens(Long id, Long contaId);

    long countByContaId(Long contaId);

    @Query("SELECT COALESCE(SUM(v.valorTotal), 0) FROM Venda v WHERE v.conta.id = :contaId")
    BigDecimal sumTotalVendasByContaId(Long contaId);
}