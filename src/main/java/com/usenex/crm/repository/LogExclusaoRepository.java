package com.usenex.crm.repository;

import com.usenex.crm.model.LogExclusao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LogExclusaoRepository extends JpaRepository<LogExclusao, Long> {

    @Query("SELECT l FROM LogExclusao l JOIN FETCH l.usuario WHERE l.conta.id = :contaId ORDER BY l.dataHora DESC")
    List<LogExclusao> findByContaIdOrderByDataHoraDesc(Long contaId);

    long countByContaIdAndLidoSubadminFalse(Long contaId);

    @Modifying
    @Query("UPDATE LogExclusao l SET l.lidoSubadmin = TRUE WHERE l.conta.id = :contaId AND l.lidoSubadmin = FALSE")
    void marcarTodosComoLidos(Long contaId);
}
