package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Fornecedor;
import com.usenex.crm.model.Produto;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.FornecedorRepository;
import com.usenex.crm.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final ContaRepository contaRepository;
    private final FornecedorRepository fornecedorRepository;

    public ProdutoService(ProdutoRepository produtoRepository,
                          ContaRepository contaRepository,
                          FornecedorRepository fornecedorRepository) {
        this.produtoRepository = produtoRepository;
        this.contaRepository = contaRepository;
        this.fornecedorRepository = fornecedorRepository;
    }

    public List<Produto> listarPorConta(Long contaId) {
        return produtoRepository.findByContaIdComFornecedor(contaId);
    }

    public Produto buscarPorIdEConta(Long id, Long contaId) {
        return produtoRepository.findByIdAndContaId(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }

    @Transactional
    public Produto salvar(Produto produto, Long fornecedorId, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
        produto.setConta(conta);

        if (fornecedorId != null) {
            Fornecedor fornecedor = fornecedorRepository.findByIdAndContaId(fornecedorId, contaId).orElse(null);
            produto.setFornecedor(fornecedor);
        } else {
            produto.setFornecedor(null);
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Produto produto = buscarPorIdEConta(id, contaId);
        produtoRepository.delete(produto);
    }
}
