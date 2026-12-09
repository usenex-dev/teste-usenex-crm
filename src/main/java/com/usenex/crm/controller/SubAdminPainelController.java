package com.usenex.crm.controller;

import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.Conta;
import com.usenex.crm.repository.*;
import com.usenex.crm.service.LogExclusaoService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/subadmin")
public class SubAdminPainelController {

    private final ContaRepository contaRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final FornecedorRepository fornecedorRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoRepository servicoRepository;
    private final ClienteRepository clienteRepository;
    private final PromocaoRepository promocaoRepository;
    private final VendaRepository vendaRepository;
    private final LogExclusaoService logExclusaoService;

    public SubAdminPainelController(ContaRepository contaRepository,
                                   FuncionarioRepository funcionarioRepository,
                                   FornecedorRepository fornecedorRepository,
                                   ProdutoRepository produtoRepository,
                                   ServicoRepository servicoRepository,
                                   ClienteRepository clienteRepository,
                                   PromocaoRepository promocaoRepository,
                                   VendaRepository vendaRepository,
                                   LogExclusaoService logExclusaoService) {
        this.contaRepository = contaRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.produtoRepository = produtoRepository;
        this.servicoRepository = servicoRepository;
        this.clienteRepository = clienteRepository;
        this.promocaoRepository = promocaoRepository;
        this.vendaRepository = vendaRepository;
        this.logExclusaoService = logExclusaoService;
    }

    @GetMapping("/painel")
    public String painel(@AuthenticationPrincipal UsuarioAutenticado usuario, Model model) {
        Long contaId = usuario.getContaId();
        Conta conta = (contaId != null) ? contaRepository.findByIdComRelacionamentos(contaId).orElse(null) : null;

        model.addAttribute("usuario", usuario);
        model.addAttribute("conta", conta);
        model.addAttribute("menuAtivo", "painel");
        model.addAttribute("totalFuncionarios", contaId != null ? funcionarioRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalFornecedores", contaId != null ? fornecedorRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalProdutos", contaId != null ? produtoRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalServicos", contaId != null ? servicoRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalClientes", contaId != null ? clienteRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalPromocoes", contaId != null ? promocaoRepository.countByContaId(contaId) : 0);
        model.addAttribute("totalVendas", contaId != null ? vendaRepository.countByContaId(contaId) : 0);
        model.addAttribute("faturamentoTotal", contaId != null ? vendaRepository.sumTotalVendasByContaId(contaId) : 0);
        model.addAttribute("alertasEstoqueBaixo", contaId != null ? produtoRepository.countEstoqueBaixo(contaId) : 0);
        model.addAttribute("totalNaoLidos", contaId != null ? logExclusaoService.contarNaoLidos(contaId) : 0);

        return "subadmin/painel";
    }
}
