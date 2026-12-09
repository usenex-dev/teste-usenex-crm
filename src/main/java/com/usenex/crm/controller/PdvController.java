package com.usenex.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.usenex.crm.dto.RegistroVendaDTO;
import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Venda;
import com.usenex.crm.model.enums.FormaPagamento;
import com.usenex.crm.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pdv")
public class PdvController {

    private final VendaService vendaService;
    private final ProdutoService produtoService;
    private final ServicoService servicoService;
    private final ClienteService clienteService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PdvController(VendaService vendaService,
                         ProdutoService produtoService,
                         ServicoService servicoService,
                         ClienteService clienteService) {
        this.vendaService = vendaService;
        this.produtoService = produtoService;
        this.servicoService = servicoService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String abrirCaixa(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "pdv");
        model.addAttribute("produtos", produtoService.listarPorConta(contaId));
        model.addAttribute("servicos", servicoService.listarPorConta(contaId));
        model.addAttribute("clientes", clienteService.listarPorConta(contaId));
        model.addAttribute("formasPagamento", FormaPagamento.values());
        return "pdv/caixa";
    }

    @PostMapping("/finalizar")
    public String finalizarVenda(@RequestParam("vendaJson") String vendaJson,
                                 @AuthenticationPrincipal UsuarioAutenticado usuario,
                                 RedirectAttributes redirect) {
        try {
            RegistroVendaDTO dto = objectMapper.readValue(vendaJson, RegistroVendaDTO.class);
            Venda vendaSalva = vendaService.registrarVenda(dto, usuario);
            redirect.addFlashAttribute("sucesso", "Venda #" + vendaSalva.getId() + " finalizada com sucesso!");
            return "redirect:/pdv/comprovante/" + vendaSalva.getId();
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/pdv";
        }
    }

    @GetMapping("/comprovante/{id}")
    public String exibirComprovante(@PathVariable Long id,
                                   @AuthenticationPrincipal UsuarioAutenticado usuario,
                                   Model model) {
        Venda venda = vendaService.buscarPorIdEConta(id, usuario.getContaId());
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "pdv");
        model.addAttribute("venda", venda);
        return "pdv/comprovante";
    }

    @GetMapping("/historico")
    public String historico(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "historico");
        model.addAttribute("vendas", vendaService.listarPorConta(usuario.getContaId()));
        return "pdv/historico";
    }
}
