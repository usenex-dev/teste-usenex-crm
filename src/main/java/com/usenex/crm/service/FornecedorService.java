package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Fornecedor;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.FornecedorRepository;
import com.usenex.crm.util.ValidadorDocumentoUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final ContaRepository contaRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository, ContaRepository contaRepository) {
        this.fornecedorRepository = fornecedorRepository;
        this.contaRepository = contaRepository;
    }

    public List<Fornecedor> listarPorConta(Long contaId) {
        return fornecedorRepository.findByContaIdComEndereco(contaId);
    }

    public Fornecedor buscarPorIdEConta(Long id, Long contaId) {
        return fornecedorRepository.findByIdAndContaIdComEndereco(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));
    }

    @Transactional
    public Fornecedor salvar(Fornecedor fornecedor, Long contaId) {
        if (!ValidadorDocumentoUtil.isCpfOuCnpjValido(fornecedor.getCnpjCpf())) {
            throw new IllegalArgumentException("CPF ou CNPJ inválido.");
        }
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
        fornecedor.setConta(conta);
        return fornecedorRepository.save(fornecedor);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Fornecedor fornecedor = buscarPorIdEConta(id, contaId);
        fornecedorRepository.delete(fornecedor);
    }
}