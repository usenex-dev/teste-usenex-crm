package com.usenex.crm.service;

import com.usenex.crm.model.Cliente;
import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Usuario;
import com.usenex.crm.model.enums.PerfilUsuario;
import com.usenex.crm.repository.ClienteRepository;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.UsuarioRepository;
import com.usenex.crm.util.ValidadorSenhaUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ContaRepository contaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepository clienteRepository,
                          ContaRepository contaRepository,
                          UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.contaRepository = contaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Cliente> listarPorConta(Long contaId) {
        return clienteRepository.findByContaIdComEndereco(contaId);
    }

    public Cliente buscarPorIdEConta(Long id, Long contaId) {
        return clienteRepository.findByIdAndContaIdComEndereco(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
    }

    @Transactional
    public Cliente autoCadastrar(Cliente cliente, String senha, Long contaId) {
        String numLimpo = cliente.getTelefone().replaceAll("\\D", "");
        if (numLimpo.isEmpty()) {
            throw new IllegalArgumentException("Telefone é obrigatório.");
        }
        if (usuarioRepository.existsByLogin(numLimpo)) {
            throw new IllegalArgumentException("Já existe uma conta de cliente com este telefone: " + cliente.getTelefone());
        }
        if (!ValidadorSenhaUtil.isSenhaForte(senha)) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres (maiúscula, minúscula, número e caractere especial).");
        }

        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));

        Usuario usuario = new Usuario();
        usuario.setLogin(numLimpo);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setPerfil(PerfilUsuario.CLIENTE);
        usuario.setConta(conta);
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        cliente.setConta(conta);
        cliente.setUsuario(usuario);
        cliente.setTelefone(numLimpo);
        cliente.setTelefoneValidado(true);

        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente cadastrarPeloVendedor(Cliente cliente, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada."));
        cliente.setConta(conta);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Cliente c = buscarPorIdEConta(id, contaId);
        clienteRepository.delete(c);
    }
}
