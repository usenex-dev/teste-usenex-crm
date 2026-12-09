package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.ConfiguracaoPixMaster;
import com.usenex.crm.model.enums.StatusCobrancaPix;
import com.usenex.crm.service.CobrancaPixService;
import com.usenex.crm.service.ContaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/pix")
public class PixAdminController {

    private final CobrancaPixService cobrancaPixService;
    private final ContaService contaService;

    public PixAdminController(CobrancaPixService cobrancaPixService, ContaService contaService) {
        this.cobrancaPixService = cobrancaPixService;
        this.contaService = contaService;
    }

    @GetMapping("/configuracao")
    public String configuracao(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "pix-config");
        model.addAttribute("configPix", cobrancaPixService.obterConfiguracao());
        return "admin/pix-config";
    }

    @PostMapping("/configuracao")
    public String salvarConfiguracao(@Valid @ModelAttribute("configPix") ConfiguracaoPixMaster configPix,
                                     BindingResult result,
                                     RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("erro", "Verifique os campos da configuração PIX (Nome até 25 caracteres, Cidade até 15).");
            return "redirect:/admin/pix/configuracao";
        }
        cobrancaPixService.salvarConfiguracao(configPix);
        redirect.addFlashAttribute("sucesso", "Configuração PIX salva com sucesso!");
        return "redirect:/admin/pix/configuracao";
    }

    @GetMapping("/cobrancas")
    public String cobrancas(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "pix-cobrancas");
        model.addAttribute("cobrancas", cobrancaPixService.listarCobrancas());
        model.addAttribute("contas", contaService.listarTodas());
        model.addAttribute("configPix", cobrancaPixService.obterConfiguracao());
        return "admin/pix-cobrancas";
    }

    @PostMapping("/cobrancas/gerar")
    public String gerar(@RequestParam Long contaId,
                        @RequestParam BigDecimal valor,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        try {
            String baseUrl = request.getScheme() + "://" + request.getServerName()
                    + ((request.getServerPort() == 80 || request.getServerPort() == 443) ? "" : ":" + request.getServerPort());
            cobrancaPixService.gerarCobranca(contaId, valor, baseUrl);
            redirect.addFlashAttribute("sucesso", "Cobrança PIX gerada com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/pix/cobrancas";
    }

    @PostMapping("/cobrancas/{id}/status")
    public String alterarStatus(@PathVariable Long id,
                                @RequestParam StatusCobrancaPix status,
                                RedirectAttributes redirect) {
        cobrancaPixService.atualizarStatus(id, status);
        redirect.addFlashAttribute("sucesso", "Status da cobrança atualizado para " + status.getDescricao() + ".");
        return "redirect:/admin/pix/cobrancas";
    }
}
