package com.usenex.crm.repository;

import com.usenex.crm.model.Segmento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SegmentoRepository extends JpaRepository<Segmento, Long> {
    Optional<Segmento> findByTipoIgnoreCase(String tipo);
}
