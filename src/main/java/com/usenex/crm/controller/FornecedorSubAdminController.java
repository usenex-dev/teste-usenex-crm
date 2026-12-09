package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Endereco;
import com.usenex.crm.model.Fornecedor;
import com.usenex.crm.service.FornecedorService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subadmin/fornecedores")
public class FornecedorSubAdminController {

    private final FornecedorService fornecedorService;

    public FornecedorSubAdminController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                         @RequestParam(required = false) Long editarId,
                         Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "fornecedores");
        model.addAttribute("fornecedores", fornecedorService.listarPorConta(usuario.getContaId()));

        if (editarId != null) {
            model.addAttribute("fornecedorForm", fornecedorService.buscarPorIdEConta(editarId, usuario.getContaId()));
        } else {
            Fornecedor f = new Fornecedor();
            f.setEndereco(new Endereco());
            model.addAttribute("fornecedorForm", f);
        }
        return "subadmin/fornecedores";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("fornecedorForm") Fornecedor fornecedor,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         RedirectAttributes redirect) {
        try {
            fornecedorService.salvar(fornecedor, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Fornecedor salvo com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/subadmin/fornecedores";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        try {
            fornecedorService.excluir(id, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Fornecedor excluído com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o fornecedor.");
        }
        return "redirect:/subadmin/fornecedores";
    }
}
