package com.usenex.crm.repository;

import com.usenex.crm.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    @Query("SELECT f FROM Fornecedor f JOIN FETCH f.endereco WHERE f.conta.id = :contaId ORDER BY f.nome ASC")
    List<Fornecedor> findByContaIdComEndereco(Long contaId);

    @Query("SELECT f FROM Fornecedor f JOIN FETCH f.endereco WHERE f.id = :id AND f.conta.id = :contaId")
    Optional<Fornecedor> findByIdAndContaIdComEndereco(Long id, Long contaId);

    Optional<Fornecedor> findByIdAndContaId(Long id, Long contaId);

    long countByContaId(Long contaId);
}