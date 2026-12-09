package com.usenex.crm.service;

import com.usenex.crm.model.*;
import com.usenex.crm.model.enums.FuncaoFuncionario;
import com.usenex.crm.model.enums.FuncionalidadeSistema;
import com.usenex.crm.model.enums.PerfilUsuario;
import com.usenex.crm.repository.*;
import com.usenex.crm.util.ValidadorDocumentoUtil;
import com.usenex.crm.util.ValidadorSenhaUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PermissaoFuncionarioRepository permissaoRepository;
    private final PasswordEncoder passwordEncoder;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                              ContaRepository contaRepository,
                              UsuarioRepository usuarioRepository,
                              PermissaoFuncionarioRepository permissaoRepository,
                              PasswordEncoder passwordEncoder) {
        this.funcionarioRepository = funcionarioRepository;
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
        this.permissaoRepository = permissaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Funcionario> listarPorConta(Long contaId) {
        return funcionarioRepository.findByContaIdComUsuario(contaId);
    }

    public Funcionario buscarPorIdEConta(Long id, Long contaId) {
        return funcionarioRepository.findByIdAndContaIdComRelacionamentos(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado."));
    }

    @Transactional
    public Funcionario cadastrarFuncionario(Funcionario funcionario,
                                            String senha,
                                            Long contaId) {
        if (!ValidadorDocumentoUtil.isCpfValido(ValidadorDocumentoUtil.somenteNumeros(funcionario.getCpf()))) {
            throw new IllegalArgumentException("CPF inválido.");
        }

        if (usuarioRepository.existsByLogin(funcionario.getEmail().trim())) {
            throw new IllegalArgumentException("Já existe um usuário no sistema com este e-mail: " + funcionario.getEmail());
        }

        if (!ValidadorSenhaUtil.isSenhaForte(senha)) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres (maiúscula, minúscula, número e caractere especial).");
        }

        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        PerfilUsuario perfil = funcionario.getFuncao() == FuncaoFuncionario.GERENTE
                ? PerfilUsuario.GERENTE
                : PerfilUsuario.VENDEDOR;

        Usuario usuario = new Usuario();
        usuario.setLogin(funcionario.getEmail().trim());
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setPerfil(perfil);
        usuario.setConta(conta);
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        funcionario.setConta(conta);
        funcionario.setUsuario(usuario);
        funcionario.setCpf(ValidadorDocumentoUtil.somenteNumeros(funcionario.getCpf()));
        Funcionario salvo = funcionarioRepository.save(funcionario);

        // Inicializar permissões padrão conforme a matriz RBAC do PRD
        for (FuncionalidadeSistema func : FuncionalidadeSistema.values()) {
            boolean habilitadoPadrao = false;
            if (salvo.getFuncao() == FuncaoFuncionario.GERENTE) {
                // Gerente tem acesso a quase tudo, exceto gerir segmentos/contas que é do Master
                habilitadoPadrao = true;
            } else if (salvo.getFuncao() == FuncaoFuncionario.VENDEDOR) {
                // Vendedor acessa vendas, clientes e visualização do catálogo
                habilitadoPadrao = (func == FuncionalidadeSistema.REGISTRAR_VENDAS ||
                                    func == FuncionalidadeSistema.GERIR_CLIENTES ||
                                    func == FuncionalidadeSistema.VISUALIZAR_CATALOGO);
            }
            permissaoRepository.save(new PermissaoFuncionario(salvo, func.name(), habilitadoPadrao));
        }

        return salvo;
    }

    @Transactional
    public void atualizarPermissoes(Long funcionarioId, Long contaId, Map<String, String> permissoesMarcadas) {
        Funcionario func = buscarPorIdEConta(funcionarioId, contaId);
        List<PermissaoFuncionario> lista = permissaoRepository.findByFuncionarioId(func.getId());

        for (PermissaoFuncionario p : lista) {
            boolean marcada = permissoesMarcadas.containsKey("perm_" + p.getCodigoFuncionalidade());
            p.setHabilitado(marcada);
            permissaoRepository.save(p);
        }
    }

    @Transactional
    public void marcarTelefoneValidado(Long funcionarioId, Long contaId) {
        Funcionario func = buscarPorIdEConta(funcionarioId, contaId);
        func.setTelefoneValidado(true);
        funcionarioRepository.save(func);
    }
}
