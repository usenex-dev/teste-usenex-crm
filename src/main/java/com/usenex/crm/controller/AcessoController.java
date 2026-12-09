package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.repository.CobrancaPixRepository;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.repository.SegmentoRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AcessoController {

    private final SegmentoRepository segmentoRepository;
    private final ContaRepository contaRepository;
    private final CobrancaPixRepository cobrancaPixRepository;

    public AcessoController(SegmentoRepository segmentoRepository,
                            ContaRepository contaRepository,
                            CobrancaPixRepository cobrancaPixRepository) {
        this.segmentoRepository = segmentoRepository;
        this.contaRepository = contaRepository;
        this.cobrancaPixRepository = cobrancaPixRepository;
    }

    @GetMapping({"/", "/splash"})
    public String exibirSplash() {
        return "splash";
    }

    @GetMapping("/login")
    public String exibirLogin() {
        return "login";
    }

    @GetMapping("/admin/painel")
    public String painelAdminMaster(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "painel");
        model.addAttribute("totalSegmentos", segmentoRepository.count());
        model.addAttribute("totalContas", contaRepository.count());
        model.addAttribute("totalCobrancas", cobrancaPixRepository.count());
        return "admin/painel";
    }

    @GetMapping("/gerente/painel")
    public String painelGerente(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("tituloPainel", "Painel Gerente");
        return "painel/inicio";
    }

    @GetMapping("/vendedor/painel")
    public String painelVendedor(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("tituloPainel", "Painel Vendedor");
        return "painel/inicio";
    }
}