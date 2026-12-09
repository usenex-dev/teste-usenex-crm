package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Cliente;
import com.usenex.crm.model.Endereco;
import com.usenex.crm.service.ClienteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subadmin/clientes")
public class ClienteSubAdminController {

    private final ClienteService clienteService;

    public ClienteSubAdminController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario,
                         @RequestParam(required = false) Long editarId,
                         Model model) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("menuAtivo", "clientes");
        model.addAttribute("clientes", clienteService.listarPorConta(usuario.getContaId()));

        if (editarId != null) {
            model.addAttribute("clienteForm", clienteService.buscarPorIdEConta(editarId, usuario.getContaId()));
        } else {
            Cliente c = new Cliente();
            c.setEndereco(new Endereco());
            model.addAttribute("clienteForm", c);
        }
        return "subadmin/clientes";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("clienteForm") Cliente cliente,
                         @AuthenticationPrincipal UsuarioAutenticado usuario,
                         RedirectAttributes redirect) {
        try {
            clienteService.cadastrarPeloVendedor(cliente, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Cliente salvo com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/subadmin/clientes";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioAutenticado usuario,
                          RedirectAttributes redirect) {
        try {
            clienteService.excluir(id, usuario.getContaId());
            redirect.addFlashAttribute("sucesso", "Cliente excluído com sucesso!");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o cliente.");
        }
        return "redirect:/subadmin/clientes";
    }
}
