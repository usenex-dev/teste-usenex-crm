package com.usenex.crm.controller;

import com.usenex.crm.dto.DisparoWhatsAppDTO;
import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Cliente;
import com.usenex.crm.model.Promocao;
import com.usenex.crm.model.enums.TipoDisparoPromocao;
import com.usenex.crm.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/subadmin/promocoes")
public class PromocaoSubAdminController {

    private final PromocaoService promocaoService;
    private final ProdutoService produtoService;
    private final ServicoService servicoService;
    private final ClienteService clienteService;
    private final WhatsAppMockService whatsAppMockService;
    private final LogExclusaoService logExclusaoService;

    public PromocaoSubAdminController(PromocaoService promocaoService,
                                     ProdutoService produtoService,
                                     ServicoService servicoService,
                                     ClienteService clienteService,
                                     WhatsAppMockService whatsAppMockService,
                                     LogExclusaoService logExclusaoService) {
        this.promocaoService = promocaoService;
        this.produtoService = produtoService;
        this.servicoService = servicoService;
        this.clienteService = clienteService;
        this.whatsAppMockService = whatsAppMockService;
        this.logExclusaoService = logExclusaoService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "promocoes");
        model.addAttribute("promocoes", promocaoService.listarPorConta(contaId));
        model.addAttribute("produtosVencimento", promocaoService.sugerirProdutosProximosVencimento(contaId));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));
        return "subadmin/promocoes";
    }

    @GetMapping("/nova")
    public String nova(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "promocoes");
        model.addAttribute("promocao", new Promocao());
        model.addAttribute("tiposDisparo", TipoDisparoPromocao.values());
        model.addAttribute("produtos", produtoService.listarPorConta(contaId));
        model.addAttribute("servicos", servicoService.listarPorConta(contaId));
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));
        return "subadmin/promocao-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Promocao promocao,
                         @RequestParam(required = false) List<Long> produtoIds,
                         @RequestParam(required = false) List<Long> servicoIds,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         RedirectAttributes redirect) {
        try {
            promocaoService.salvar(promocao, produtoIds, servicoIds, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Promoção salva com sucesso!");
            return "redirect:/subadmin/promocoes";
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/subadmin/promocoes/nova";
        }
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id,
                                 @AuthenticationPrincipal UsuarioAutenticado usuario,
                                 RedirectAttributes redirect) {
        promocaoService.alternarStatus(id, usuario.getContaId());
        redirect.addFlashAttribute("sucesso", "Status da promoção atualizado!");
        return "redirect:/subadmin/promocoes";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        promocaoService.excluir(id, usuario.getContaId());
        redirect.addFlashAttribute("sucesso", "Promoção excluída!");
        return "redirect:/subadmin/promocoes";
    }

    @GetMapping("/{id}/disparar")
    public String telaDisparo(@PathVariable Long id,
                              @AuthenticationPrincipal UsuarioAutenticado usuario,
                              HttpServletRequest request,
                              Model model) {
        Long contaId = usuario.getContaId();
        Promocao promocao = promocaoService.buscarPorIdEConta(id, contaId);
        List<Cliente> clientes = clienteService.listarPorConta(contaId);

        String baseUrl = request.getScheme() + "://" + request.getServerName()
                + ((request.getServerPort() == 80 || request.getServerPort() == 443) ? "" : ":" + request.getServerPort());
        String linkCatalogo = baseUrl + "/loja/" + contaId + "/catalogo";

        List<DisparoWhatsAppDTO> disparos = whatsAppMockService.dispararPromocao(promocao, clientes, linkCatalogo);

        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "promocoes");
        model.addAttribute("promocao", promocao);
        model.addAttribute("disparos", disparos);
        model.addAttribute("totalNaoLidos", logExclusaoService.contarNaoLidos(contaId));

        return "subadmin/promocao-disparo";
    }
}
