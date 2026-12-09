package com.usenex.crm.repository;

import com.usenex.crm.model.CobrancaPix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CobrancaPixRepository extends JpaRepository<CobrancaPix, Long> {

    @Query("SELECT c FROM CobrancaPix c JOIN FETCH c.conta ORDER BY c.dataCriacao DESC")
    List<CobrancaPix> findAllComConta();

    @Query("SELECT c FROM CobrancaPix c JOIN FETCH c.conta WHERE c.codigoPublico = :codigoPublico")
    Optional<CobrancaPix> findByCodigoPublicoComConta(String codigoPublico);

    long countByContaSegmentoId(Long segmentoId);
}
