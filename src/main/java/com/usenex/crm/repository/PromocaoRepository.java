package com.usenex.crm.repository;

import com.usenex.crm.model.Promocao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PromocaoRepository extends JpaRepository<Promocao, Long> {

    @Query("SELECT DISTINCT p FROM Promocao p LEFT JOIN FETCH p.produtos LEFT JOIN FETCH p.servicos WHERE p.conta.id = :contaId ORDER BY p.criadoEm DESC")
    List<Promocao> findAllPorContaComItens(Long contaId);

    @Query("SELECT DISTINCT p FROM Promocao p LEFT JOIN FETCH p.produtos LEFT JOIN FETCH p.servicos WHERE p.id = :id AND p.conta.id = :contaId")
    Optional<Promocao> findByIdAndContaIdComItens(Long id, Long contaId);

    @Query("SELECT DISTINCT p FROM Promocao p LEFT JOIN FETCH p.produtos LEFT JOIN FETCH p.servicos WHERE p.conta.id = :contaId AND p.ativo = TRUE AND p.prazo >= :hoje ORDER BY p.prazo ASC")
    List<Promocao> findPromocoesVigentesPorConta(Long contaId, LocalDate hoje);

    long countByContaId(Long contaId);
}
