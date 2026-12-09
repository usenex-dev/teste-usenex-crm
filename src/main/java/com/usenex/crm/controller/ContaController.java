package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Conta;
import com.usenex.crm.model.Endereco;
import com.usenex.crm.service.ContaService;
import com.usenex.crm.service.SegmentoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/contas")
public class ContaController {

    private final ContaService contaService;
    private final SegmentoService segmentoService;

    public ContaController(ContaService contaService, SegmentoService segmentoService) {
        this.contaService = contaService;
        this.segmentoService = segmentoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "contas");
        model.addAttribute("contas", contaService.listarTodas());
        return "admin/contas";
    }

    @GetMapping("/nova")
    public String nova(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Conta conta = new Conta();
        conta.setEndereco(new Endereco());
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "contas");
        model.addAttribute("conta", conta);
        model.addAttribute("segmentos", segmentoService.listarTodos());
        return "admin/conta-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "contas");
        model.addAttribute("conta", contaService.buscarPorId(id));
        model.addAttribute("segmentos", segmentoService.listarTodos());
        return "admin/conta-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Conta conta,
                         @RequestParam("segmentoId") Long segmentoId,
                         RedirectAttributes redirect) {
        try {
            contaService.salvar(conta, segmentoId);
            redirect.addFlashAttribute("sucesso", "Conta salva com sucesso!");
            return "redirect:/admin/contas";
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return conta.getId() != null ? "redirect:/admin/contas/editar/" + conta.getId() : "redirect:/admin/contas/nova";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            contaService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Conta excluída com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir a conta (verifique se há usuários ou cobranças vinculadas).");
        }
        return "redirect:/admin/contas";
    }
}
