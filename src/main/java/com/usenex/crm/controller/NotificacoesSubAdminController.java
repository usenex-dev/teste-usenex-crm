package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.service.LogExclusaoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subadmin/notificacoes")
public class NotificacoesSubAdminController {

    private final LogExclusaoService logExclusaoService;

    public NotificacoesSubAdminController(LogExclusaoService logExclusaoService) {
        this.logExclusaoService = logExclusaoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "notificacoes");
        model.addAttribute("logs", logExclusaoService.listarPorConta(usuario.getContaId()));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(usuario.getContaId()));
        return "subadmin/notificacoes";
    }

    @PostMapping("/marcar-lidos")
    public String marcarLidos(@AuthenticationPrincipal UsuarioAutenticado usuario, RedirectAttributes redirect) {
        logExclusaoService.marcarTodosComoLidos(usuario.getContaId());
        redirect.addFlashAttribute("sucesso", "Todas as notificações foram marcadas como lidas.");
        return "redirect:/subadmin/notificacoes";
    }
}
