package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.LogExclusao;
import com.usenex.crm.model.Usuario;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.LogExclusaoRepository;
import com.usenex.crm.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LogExclusaoService {

    private final LogExclusaoRepository logRepository;
    private final UsuarioRepository usuarioRepository;
    private final ContaRepository contaRepository;

    public LogExclusaoService(LogExclusaoRepository logRepository,
                              UsuarioRepository usuarioRepository,
                              ContaRepository contaRepository) {
        this.logRepository = logRepository;
        this.usuarioRepository = usuarioRepository;
        this.contaRepository = contaRepository;
    }

    @Transactional
    public void registrarExclusao(String entidade, String itemNome, Long usuarioId, Long contaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        Conta conta = contaRepository.findById(contaId).orElse(null);
        if (usuario != null && conta != null) {
            LogExclusao log = new LogExclusao(entidade, itemNome, usuario, conta);
            logRepository.save(log);
        }
    }

    public List<LogExclusao> listarPorConta(Long contaId) {
        return logRepository.findByContaIdOrderByDataHoraDesc(contaId);
    }

    public long contarNaoLidos(Long contaId) {
        return logRepository.countByContaIdAndLidoSubadminFalse(contaId);
    }

    @Transactional
    public void marcarTodosComoLidos(Long contaId) {
        logRepository.marcarTodosComoLidos(contaId);
    }
}
