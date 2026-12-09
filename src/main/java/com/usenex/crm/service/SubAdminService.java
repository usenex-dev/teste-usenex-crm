package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Usuario;
import com.usenex.crm.model.enums.PerfilUsuario;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.UsuarioRepository;
import com.usenex.crm.util.ValidadorSenhaUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubAdminService {

    private final UsuarioRepository usuarioRepository;
    private final ContaRepository contaRepository;
    private final PasswordEncoder passwordEncoder;

    public SubAdminService(UsuarioRepository usuarioRepository,
                           ContaRepository contaRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.contaRepository = contaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarSubAdmins() {
        return usuarioRepository.findByPerfilComConta(PerfilUsuario.SUB_ADMIN);
    }

    @Transactional
    public Usuario criarSubAdmin(String login, String senhaPura, Long contaId) {
        String loginLimpo = login == null ? "" : login.trim();
        if (loginLimpo.isEmpty()) {
            throw new IllegalArgumentException("O login do Sub-admin é obrigatório.");
        }
        if (usuarioRepository.existsByLogin(loginLimpo)) {
            throw new IllegalArgumentException("Este login já está em uso no sistema.");
        }
        if (!ValidadorSenhaUtil.isSenhaForte(senhaPura)) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres, incluindo letra maiúscula, minúscula, número e caractere especial.");
        }

        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta/Empresa selecionada não encontrada."));

        Usuario subAdmin = new Usuario();
        subAdmin.setLogin(loginLimpo);
        subAdmin.setSenha(passwordEncoder.encode(senhaPura));
        subAdmin.setPerfil(PerfilUsuario.SUB_ADMIN);
        subAdmin.setConta(conta);
        subAdmin.setAtivo(true);

        return usuarioRepository.save(subAdmin);
    }

    @Transactional
    public void alternarStatus(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        usuario.setAtivo(!Boolean.TRUE.equals(usuario.getAtivo()));
        usuarioRepository.save(usuario);
    }
}
