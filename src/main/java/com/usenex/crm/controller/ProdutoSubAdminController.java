package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Produto;
import com.usenex.crm.model.enums.UnidadeMedidaProduto;
import com.usenex.crm.service.FornecedorService;
import com.usenex.crm.service.LogExclusaoService;
import com.usenex.crm.service.ProdutoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subadmin/produtos")
public class ProdutoSubAdminController {

    private final ProdutoService produtoService;
    private final FornecedorService fornecedorService;
    private final LogExclusaoService logExclusaoService;

    public ProdutoSubAdminController(ProdutoService produtoService,
                                     FornecedorService fornecedorService,
                                     LogExclusaoService logExclusaoService) {
        this.produtoService = produtoService;
        this.fornecedorService = fornecedorService;
        this.logExclusaoService = logExclusaoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "produtos");
        model.addAttribute("produtos", produtoService.listarPorConta(contaId));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));
        return "subadmin/produtos";
    }

    @GetMapping("/novo")
    public String novo(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "produtos");
        model.addAttribute("produto", new Produto());
        model.addAttribute("unidades", UnidadeMedidaProduto.values());
        model.addAttribute("fornecedores", fornecedorService.listarPorConta(contaId));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));
        return "subadmin/produto-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "produtos");
        model.addAttribute("produto", produtoService.buscarPorIdEConta(id, contaId));
        model.addAttribute("unidades", UnidadeMedidaProduto.values());
        model.addAttribute("fornecedores", fornecedorService.listarPorConta(contaId));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));
        return "subadmin/produto-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Produto produto,
                         @RequestParam(required = false) Long fornecedorId,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         RedirectAttributes redirect) {
        try {
            produtoService.salvar(produto, fornecedorId, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Produto salvo com sucesso!");
            return "redirect:/subadmin/produtos";
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return produto.getId() != null ? "redirect:/subadmin/produtos/editar/" + produto.getId() : "redirect:/subadmin/produtos/novo";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        try {
            Long contaId = usuario.getContaId();
            Produto produto = produtoService.buscarPorIdEConta(id, contaId);
            String nome = produto.getNome();
            produtoService.excluir(id, contaId);

            // Auditoria de Exclusões (RF08)
            logExclusaoService.registrarExclusao("PRODUTO", nome, usuario.getId(), contaId);

            redirect.addFlashAttribute("sucesso", "Produto excluído com sucesso (exclusão auditada no sistema)!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o produto.");
        }
        return "redirect:/subadmin/produtos";
    }
}
