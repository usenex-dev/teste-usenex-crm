package com.usenex.crm.repository;

import com.usenex.crm.model.PermissaoFuncionario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PermissaoFuncionarioRepository extends JpaRepository<PermissaoFuncionario, Long> {
    List<PermissaoFuncionario> findByFuncionarioId(Long funcionarioId);
    Optional<PermissaoFuncionario> findByFuncionarioIdAndCodigoFuncionalidade(Long funcionarioId, String codigoFuncionalidade);
}
