package com.usenex.crm.controller;

import com.usenex.crm.model.CobrancaPix;
import com.usenex.crm.service.CobrancaPixService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PixPublicoController {

    private final CobrancaPixService cobrancaPixService;

    public PixPublicoController(CobrancaPixService cobrancaPixService) {
        this.cobrancaPixService = cobrancaPixService;
    }

    @GetMapping("/pix/cobranca/{codigo}")
    public String exibirCobrancaPublica(@PathVariable String codigo, Model model) {
        CobrancaPix cobranca = cobrancaPixService.buscarPorCodigoPublico(codigo).orElse(null);
        model.addAttribute("cobranca", cobranca);
        return "pix/cobranca-publica";
    }
}
