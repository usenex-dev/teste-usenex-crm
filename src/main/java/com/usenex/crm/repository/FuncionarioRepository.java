package com.usenex.crm.repository;

import com.usenex.crm.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    @Query("SELECT f FROM Funcionario f JOIN FETCH f.usuario LEFT JOIN FETCH f.permissoes WHERE f.conta.id = :contaId ORDER BY f.nome ASC")
    List<Funcionario> findByContaIdComUsuario(Long contaId);

    @Query("SELECT f FROM Funcionario f JOIN FETCH f.usuario LEFT JOIN FETCH f.permissoes WHERE f.id = :id AND f.conta.id = :contaId")
    Optional<Funcionario> findByIdAndContaIdComRelacionamentos(Long id, Long contaId);

    Optional<Funcionario> findByCpfAndContaId(String cpf, Long contaId);
    long countByContaId(Long contaId);
}
