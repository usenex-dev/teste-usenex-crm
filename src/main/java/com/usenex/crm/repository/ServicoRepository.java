package com.usenex.crm.repository;

import com.usenex.crm.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findByContaIdOrderByNomeAsc(Long contaId);
    Optional<Servico> findByIdAndContaId(Long id, Long contaId);
    long countByContaId(Long contaId);
}
