package com.usenex.crm.controller;

import com.usenex.crm.model.Cliente;
import com.usenex.crm.model.Endereco;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CadastroClientePublicoController {

    private final ClienteService clienteService;
    private final ContaRepository contaRepository;

    public CadastroClientePublicoController(ClienteService clienteService, ContaRepository contaRepository) {
        this.clienteService = clienteService;
        this.contaRepository = contaRepository;
    }

    @GetMapping("/cadastro-cliente")
    public String exibirFormulario(@RequestParam(required = false) Long contaId, Model model) {
        Cliente cliente = new Cliente();
        cliente.setEndereco(new Endereco());
        model.addAttribute("cliente", cliente);
        model.addAttribute("contas", contaRepository.findAllComRelacionamentos());
        model.addAttribute("contaPreSelecionada", contaId);
        return "cliente/cadastro-publico";
    }

    @PostMapping("/cadastro-cliente")
    public String cadastrar(@ModelAttribute Cliente cliente,
                            @RequestParam String senha,
                            @RequestParam Long contaId,
                            RedirectAttributes redirect) {
        try {
            clienteService.autoCadastrar(cliente, senha, contaId);
            redirect.addFlashAttribute("sucesso", "Cadastro realizado com sucesso! Você já pode entrar com seu telefone e senha.");
            return "redirect:/login";
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cadastro-cliente?contaId=" + (contaId != null ? contaId : "");
        }
    }
}
