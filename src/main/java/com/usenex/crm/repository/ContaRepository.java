package com.usenex.crm.repository;

import com.usenex.crm.model.Conta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    Optional<Conta> findByCpfCnpj(String cpfCnpj);

    @Query("SELECT c FROM Conta c JOIN FETCH c.segmento JOIN FETCH c.endereco ORDER BY c.nome ASC")
    List<Conta> findAllComRelacionamentos();

    @Query("SELECT c FROM Conta c JOIN FETCH c.segmento JOIN FETCH c.endereco WHERE c.id = :id")
    Optional<Conta> findByIdComRelacionamentos(Long id);

    @Query("SELECT c FROM Conta c JOIN FETCH c.segmento JOIN FETCH c.endereco WHERE c.segmento.id = :segmentoId ORDER BY c.nome ASC")
    List<Conta> findBySegmentoIdComRelacionamentos(Long segmentoId);

    long countBySegmentoId(Long segmentoId);

    long countBySegmentoIdAndAtivoTrue(Long segmentoId);
}
