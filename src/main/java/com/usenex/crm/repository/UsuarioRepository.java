package com.usenex.crm.repository;

import com.usenex.crm.model.Usuario;
import com.usenex.crm.model.enums.PerfilUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.conta WHERE u.perfil = :perfil ORDER BY u.login ASC")
    List<Usuario> findByPerfilComConta(PerfilUsuario perfil);
}
