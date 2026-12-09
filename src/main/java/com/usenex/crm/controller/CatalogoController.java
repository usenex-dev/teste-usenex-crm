package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Promocao;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.service.ProdutoService;
import com.usenex.crm.service.PromocaoService;
import com.usenex.crm.service.ServicoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CatalogoController {

    private final ContaRepository contaRepository;
    private final ProdutoService produtoService;
    private final ServicoService servicoService;
    private final PromocaoService promocaoService;

    public CatalogoController(ContaRepository contaRepository,
                              ProdutoService produtoService,
                              ServicoService servicoService,
                              PromocaoService promocaoService) {
        this.contaRepository = contaRepository;
        this.produtoService = produtoService;
        this.servicoService = servicoService;
        this.promocaoService = promocaoService;
    }

    @GetMapping("/loja/{contaId}/catalogo")
    public String catalogoPublico(@PathVariable Long contaId, Model model) {
        return carregarDadosCatalogo(contaId, null, model);
    }

    @GetMapping("/cliente/catalogo")
    public String catalogoClienteLogado(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        return carregarDadosCatalogo(usuario.getContaId(), usuario, model);
    }

    private String carregarDadosCatalogo(Long contaId, UsuarioAutenticado usuario, Model model) {
        Conta conta = contaRepository.findByIdComRelacionamentos(contaId).orElse(null);
        if (conta == null) {
            model.addAttribute("erro", "Loja não encontrada.");
            return "error";
        }

        List<Promocao> promocoes = promocaoService.listarVigentesPorConta(contaId);

        // Mapear descontos para cada produto
        Map<Long, BigDecimal> precosPromocionaisProdutos = new HashMap<>();
        for (Promocao promo : promocoes) {
            promo.getProdutos().forEach(prod -> {
                BigDecimal fator = BigDecimal.ONE.subtract(promo.getDesconto().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
                BigDecimal precoComDesconto = prod.getPreco().multiply(fator).setScale(2, RoundingMode.HALF_UP);
                precosPromocionaisProdutos.put(prod.getId(), precoComDesconto);
            });
        }

        model.addAttribute("conta", conta);
        model.addAttribute("usuario", usuario);
        model.addAttribute("promocoes", promocoes);
        model.addAttribute("produtos", produtoService.listarPorConta(contaId));
        model.addAttribute("servicos", servicoService.listarPorConta(contaId));
        model.addAttribute("precosPromocionais", precosPromocionaisProdutos);

        return "catalogo/catalogo-digital";
    }
}
