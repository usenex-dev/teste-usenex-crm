package com.usenex.crm.repository;

import com.usenex.crm.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("SELECT c FROM Cliente c JOIN FETCH c.endereco LEFT JOIN FETCH c.usuario WHERE c.conta.id = :contaId ORDER BY c.nome ASC")
    List<Cliente> findByContaIdComEndereco(Long contaId);

    @Query("SELECT c FROM Cliente c JOIN FETCH c.endereco LEFT JOIN FETCH c.usuario WHERE c.id = :id AND c.conta.id = :contaId")
    Optional<Cliente> findByIdAndContaIdComEndereco(Long id, Long contaId);

    Optional<Cliente> findByIdAndContaId(Long id, Long contaId);

    Optional<Cliente> findByTelefoneAndContaId(String telefone, Long contaId);

    long countByContaId(Long contaId);
}