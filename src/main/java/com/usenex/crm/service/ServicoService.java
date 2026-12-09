package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Servico;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final ContaRepository contaRepository;

    public ServicoService(ServicoRepository servicoRepository, ContaRepository contaRepository) {
        this.servicoRepository = servicoRepository;
        this.contaRepository = contaRepository;
    }

    public List<Servico> listarPorConta(Long contaId) {
        return servicoRepository.findByContaIdOrderByNomeAsc(contaId);
    }

    public Servico buscarPorIdEConta(Long id, Long contaId) {
        return servicoRepository.findByIdAndContaId(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Serviço não encontrado."));
    }

    @Transactional
    public Servico salvar(Servico servico, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
        servico.setConta(conta);
        return servicoRepository.save(servico);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Servico servico = buscarPorIdEConta(id, contaId);
        servicoRepository.delete(servico);
    }
}
