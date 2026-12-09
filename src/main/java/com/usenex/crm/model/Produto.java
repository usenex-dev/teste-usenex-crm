package com.usenex.crm.model;

import com.usenex.crm.model.enums.UnidadeMedidaProduto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do produto é obrigatório.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @NotNull(message = "A unidade de medida é obrigatória.")
    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_medida", nullable = false)
    private UnidadeMedidaProduto unidadeMedida;

    @NotNull(message = "O preço é obrigatório.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "A quantidade é obrigatória.")
    @Column(nullable = false)
    private Integer quantidade = 0;

    @NotNull(message = "O estoque mínimo é obrigatório.")
    @Column(name = "estoque_minimo", nullable = false)
    private Integer estoqueMinimo = 0;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate validade;

    @Column(name = "dias_alerta_validade")
    private Integer diasAlertaValidade = 15;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "data_fabricacao")
    private LocalDate dataFabricacao;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "data_entrada")
    private LocalDate dataEntrada = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_id", nullable = false)
    private Conta conta;

    @Column(nullable = false)
    private Boolean ativo = true;

    public Produto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public UnidadeMedidaProduto getUnidadeMedida() { return unidadeMedida; }
    public void setUnidadeMedida(UnidadeMedidaProduto unidadeMedida) { this.unidadeMedida = unidadeMedida; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public Integer getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(Integer estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public LocalDate getValidade() { return validade; }
    public void setValidade(LocalDate validade) { this.validade = validade; }

    public Integer getDiasAlertaValidade() { return diasAlertaValidade; }
    public void setDiasAlertaValidade(Integer diasAlertaValidade) { this.diasAlertaValidade = diasAlertaValidade; }

    public LocalDate getDataFabricacao() { return dataFabricacao; }
    public void setDataFabricacao(LocalDate dataFabricacao) { this.dataFabricacao = dataFabricacao; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public Fornecedor getFornecedor() { return fornecedor; }
    public void setFornecedor(Fornecedor fornecedor) { this.fornecedor = fornecedor; }

    public Conta getConta() { return conta; }
    public void setConta(Conta conta) { this.conta = conta; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}