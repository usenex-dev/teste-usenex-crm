package com.usenex.crm.service;

import com.usenex.crm.dto.ItemVendaDTO;
import com.usenex.crm.dto.RegistroVendaDTO;
import com.usenex.crm.dto.UsuarioAutenticado;
import com.usenex.crm.model.*;
import com.usenex.crm.model.enums.PerfilUsuario;
import com.usenex.crm.model.enums.TipoItemVenda;
import com.usenex.crm.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VendaService {

    private static final BigDecimal LIMITE_DESCONTO_VENDEDOR_PERCENTUAL = new BigDecimal("5.00");

    private final VendaRepository vendaRepository;
    private final ContaRepository contaRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicoRepository servicoRepository;
    private final PasswordEncoder passwordEncoder;

    public VendaService(VendaRepository vendaRepository,
                        ContaRepository contaRepository,
                        ClienteRepository clienteRepository,
                        FuncionarioRepository funcionarioRepository,
                        UsuarioRepository usuarioRepository,
                        ProdutoRepository produtoRepository,
                        ServicoRepository servicoRepository,
                        PasswordEncoder passwordEncoder) {
        this.vendaRepository = vendaRepository;
        this.contaRepository = contaRepository;
        this.clienteRepository = clienteRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.servicoRepository = servicoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Venda> listarPorConta(Long contaId) {
        return vendaRepository.findByContaIdOrderByDataHoraDesc(contaId);
    }

    public Venda buscarPorIdEConta(Long id, Long contaId) {
        return vendaRepository.findByIdAndContaIdComItens(id, contaId)
                .orElseThrow(() -> new IllegalArgumentException("Venda não encontrada."));
    }

    @Transactional
    public Venda registrarVenda(RegistroVendaDTO dto, UsuarioAutenticado usuarioLogado) {
        Long contaId = usuarioLogado.getContaId();
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));

        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um item à venda.");
        }

        BigDecimal subtotalCalculado = BigDecimal.ZERO;

        for (ItemVendaDTO itemDto : dto.getItens()) {
            int qtd = itemDto.getQuantidade() != null ? itemDto.getQuantidade() : 1;
            BigDecimal itemSub = itemDto.getPrecoUnitario().multiply(BigDecimal.valueOf(qtd));
            itemDto.setSubtotal(itemSub);
            subtotalCalculado = subtotalCalculado.add(itemSub);
        }

        BigDecimal desconto = dto.getDesconto() != null ? dto.getDesconto() : BigDecimal.ZERO;
        if (desconto.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O desconto não pode ser negativo.");
        }
        if (desconto.compareTo(subtotalCalculado) > 0) {
            throw new IllegalArgumentException("O desconto não pode ser maior que o subtotal da venda.");
        }

        // Alçada de Desconto (RF19): Vendedor até 5%. Acima exige autorização de Gerente ou Sub-admin
        Usuario autorizador = null;
        if (usuarioLogado.getPerfil() == PerfilUsuario.VENDEDOR && subtotalCalculado.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal percentualDesconto = desconto.divide(subtotalCalculado, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));

            if (percentualDesconto.compareTo(LIMITE_DESCONTO_VENDEDOR_PERCENTUAL) > 0) {
                String loginAut = dto.getLoginAutorizador();
                String senhaAut = dto.getSenhaAutorizador();

                if (loginAut == null || loginAut.trim().isEmpty() || senhaAut == null || senhaAut.trim().isEmpty()) {
                    throw new IllegalArgumentException("Descontos acima de 5% exigem a identificação e senha de um Gerente ou Sub-admin.");
                }

                Usuario usuarioAut = usuarioRepository.findByLogin(loginAut.trim())
                        .orElseThrow(() -> new IllegalArgumentException("Usuário autorizador não encontrado."));

                if (!usuarioAut.getConta().getId().equals(contaId)) {
                    throw new IllegalArgumentException("O autorizador deve pertencer à mesma empresa.");
                }

                if (usuarioAut.getPerfil() != PerfilUsuario.GERENTE && usuarioAut.getPerfil() != PerfilUsuario.SUB_ADMIN) {
                    throw new IllegalArgumentException("O autorizador informado não possui perfil de Gerente ou Sub-admin.");
                }

                if (!passwordEncoder.matches(senhaAut, usuarioAut.getSenha())) {
                    throw new IllegalArgumentException("Senha do autorizador incorreta.");
                }

                autorizador = usuarioAut;
            }
        }

        BigDecimal totalCalculado = subtotalCalculado.subtract(desconto);

        Venda venda = new Venda();
        venda.setConta(conta);
        venda.setDataHora(LocalDateTime.now());
        venda.setSubtotal(subtotalCalculado);
        venda.setDesconto(desconto);
        venda.setValorTotal(totalCalculado);
        venda.setFormaPagamento(dto.getFormaPagamento());
        venda.setAutorizadoPor(autorizador);

        // Vínculo do Funcionário vendedor
        if (usuarioLogado.getPerfil() == PerfilUsuario.VENDEDOR || usuarioLogado.getPerfil() == PerfilUsuario.GERENTE) {
            funcionarioRepository.findByContaIdComUsuario(contaId).stream()
                    .filter(f -> f.getUsuario().getId().equals(usuarioLogado.getId()))
                    .findFirst()
                    .ifPresent(venda::setFuncionario);
        }

        // Vínculo do Cliente se selecionado
        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findByIdAndContaId(dto.getClienteId(), contaId).orElse(null);
            venda.setCliente(cliente);
        }

        // Processar itens e baixa de estoque (RF13, RF18)
        for (ItemVendaDTO itemDto : dto.getItens()) {
            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setQuantidade(itemDto.getQuantidade());
            item.setPrecoUnitario(itemDto.getPrecoUnitario());
            item.setSubtotal(itemDto.getSubtotal());

            if ("PRODUTO".equalsIgnoreCase(itemDto.getTipo())) {
                item.setTipoItem(TipoItemVenda.PRODUTO);
                Produto produto = produtoRepository.findByIdAndContaId(itemDto.getId(), contaId)
                        .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + itemDto.getNome()));

                if (produto.getQuantidade() < itemDto.getQuantidade()) {
                    throw new IllegalArgumentException("Estoque insuficiente para o produto: " + produto.getNome()
                            + " (Disponível: " + produto.getQuantidade() + ")");
                }

                // Baixa de estoque com subtração inteira
                produto.setQuantidade(produto.getQuantidade() - itemDto.getQuantidade());
                produtoRepository.save(produto);

                item.setProduto(produto);
            } else {
                item.setTipoItem(TipoItemVenda.SERVICO);
                Servico servico = servicoRepository.findByIdAndContaId(itemDto.getId(), contaId)
                        .orElseThrow(() -> new IllegalArgumentException("Serviço não encontrado: " + itemDto.getNome()));
                item.setServico(servico);
            }

            venda.getItens().add(item);
        }

        return vendaRepository.save(venda);
    }
}