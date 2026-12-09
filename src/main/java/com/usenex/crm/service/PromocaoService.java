package com.usenex.crm.service;

import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Produto;
import com.usenex.crm.model.Promocao;
import com.usenex.crm.model.Servico;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.ProdutoRepository;
import com.usenex.crm.repository.PromocaoRepository;
import com.usenex.crm.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromocaoService {

    private final PromocaoRepository promocaoRepository;
    private final ContaRepository contaRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoRepository servicoRepository;

    public PromocaoService(PromocaoRepository promocaoRepository,
                           ContaRepository contaRepository,
                           ProdutoRepository produtoRepository,
                           ServicoRepository servicoRepository) {
        this.promocaoRepository = promocaoRepository;
        this.contaRepository = contaRepository;
        this.produtoRepository = produtoRepository;
        this.servicoRepository = servicoRepository;
    }

    public List<Promocao> listarPorConta(Long contaId) {
        return promocaoRepository.findAllPorContaComItens(contaId);
    }

    public List<Promocao> listarVigentesPorConta(Long contaId) {
        return promocaoRepository.findPromocoesVigentesPorConta(contaId, LocalDate.now());
    }

    public Promocao buscarPorIdEConta(Long id, Long contaId) {
        return promocaoRepository.findByIdAndContaIdComItens(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Promoção não encontrada."));
    }

    @Transactional
    public Promocao salvar(Promocao promocao, List<Long> produtoIds, List<Long> servicoIds, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
        promocao.setConta(conta);

        if (produtoIds != null && !produtoIds.isEmpty()) {
            List<Produto> produtos = produtoRepository.findAllById(produtoIds);
            promocao.setProdutos(new HashSet<>(produtos));
        } else {
            promocao.setProdutos(new HashSet<>());
        }

        if (servicoIds != null && !servicoIds.isEmpty()) {
            List<Servico> servicos = servicoRepository.findAllById(servicoIds);
            promocao.setServicos(new HashSet<>(servicos));
        } else {
            promocao.setServicos(new HashSet<>());
        }

        return promocaoRepository.save(promocao);
    }

    @Transactional
    public void alternarStatus(Long id, Long contaId) {
        Promocao p = buscarPorIdEConta(id, contaId);
        p.setAtivo(!Boolean.TRUE.equals(p.getAtivo()));
        promocaoRepository.save(p);
    }

    @Transactional
    public void excluir(Long id, Long contaId) {
        Promocao p = buscarPorIdEConta(id, contaId);
        promocaoRepository.delete(p);
    }

    public List<Produto> sugerirProdutosProximosVencimento(Long contaId) {
        LocalDate hoje = LocalDate.now();
        return produtoRepository.findByContaIdComFornecedor(contaId).stream()
                .filter(p -> p.getValidade() != null && !p.getValidade().isBefore(hoje))
                .filter(p -> {
                    int dias = p.getDiasAlertaValidade() != null ? p.getDiasAlertaValidade() : 15;
                    LocalDate limite = hoje.plusDays(dias);
                    return !p.getValidade().isAfter(limite);
                })
                .sorted((a, b) -> a.getValidade().compareTo(b.getValidade()))
                .collect(Collectors.toList());
    }
}
