package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.service.ContaService;
import com.usenex.crm.service.SubAdminService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/subadmins")
public class SubAdminController {

    private final SubAdminService subAdminService;
    private final ContaService contaService;

    public SubAdminController(SubAdminService subAdminService, ContaService contaService) {
        this.subAdminService = subAdminService;
        this.contaService = contaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "subadmins");
        model.addAttribute("subadmins", subAdminService.listarSubAdmins());
        model.addAttribute("contas", contaService.listarTodas());
        return "admin/subadmins";
    }

    @PostMapping("/criar")
    public String criar(@RequestParam String login,
                        @RequestParam String senha,
                        @RequestParam Long contaId,
                        RedirectAttributes redirect) {
        try {
            subAdminService.criarSubAdmin(login, senha, contaId);
            redirect.addFlashAttribute("sucesso", "Acesso Sub-admin criado com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/subadmins";
    }

    @PostMapping("/status/{id}")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            subAdminService.alternarStatus(id);
            redirect.addFlashAttribute("sucesso", "Status do Sub-admin atualizado!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/subadmins";
    }
}
