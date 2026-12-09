package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Servico;
import com.usenex.crm.model.enums.UnidadeMedidaServico;
import com.usenex.crm.service.LogExclusaoService;
import com.usenex.crm.service.ServicoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subadmin/servicos")
public class ServicoSubAdminController {

    private final ServicoService servicoService;
    private final LogExclusaoService logExclusaoService;

    public ServicoSubAdminController(ServicoService servicoService, LogExclusaoService logExclusaoService) {
        this.servicoService = servicoService;
        this.logExclusaoService = logExclusaoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                         @RequestParam(required = false) Long editarId,
                         Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "servicos");
        model.addAttribute("servicos", servicoService.listarPorConta(contaId));
        model.addAttribute("unidades", UnidadeMedidaServico.values());
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));

        if (editarId != null) {
            model.addAttribute("servicoForm", servicoService.buscarPorIdEConta(editarId, contaId));
        } else {
            model.addAttribute("servicoForm", new Servico());
        }
        return "subadmin/servicos";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("servicoForm") Servico servico,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         RedirectAttributes redirect) {
        try {
            servicoService.salvar(servico, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Serviço salvo com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/subadmin/servicos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        try {
            Long contaId = usuario.getContaId();
            Servico servico = servicoService.buscarPorIdEConta(id, contaId);
            String nome = servico.getNome();
            servicoService.excluir(id, contaId);

            // Auditoria de Exclusões (RF08)
            logExclusaoService.registrarExclusao("SERVICO", nome, usuario.getId(), contaId);

            redirect.addFlashAttribute("sucesso", "Serviço excluído com sucesso (exclusão auditada no sistema)!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o serviço.");
        }
        return "redirect:/subadmin/servicos";
    }
}
