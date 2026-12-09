package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.service.RelatorioSegmentoService;
import com.usenex.crm.service.SegmentoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/relatorios")
public class RelatorioAdminController {

    private final RelatorioSegmentoService relatorioService;
    private final SegmentoService segmentoService;

    public RelatorioAdminController(RelatorioSegmentoService relatorioService,
                                    SegmentoService segmentoService) {
        this.relatorioService = relatorioService;
        this.segmentoService = segmentoService;
    }

    @GetMapping
    public String exibirRelatorios(@AuthenticationPrincipal UsuarioAutenticado usuario,
                                   @RequestParam(required = false) Long segmentoId,
                                   Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "relatorios");
        model.addAttribute("segmentos", segmentoService.listarTodos());
        model.addAttribute("segmentoSelecionado", segmentoId);
        model.addAttribute("linhas", relatorioService.gerarRelatorioConsolidado(segmentoId));
        return "admin/relatorios";
    }
}
