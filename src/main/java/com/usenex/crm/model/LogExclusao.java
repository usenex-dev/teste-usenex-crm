package com.usenex.crm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_exclusao")
public class LogExclusao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String entidade;

    @Column(name = "item_nome", nullable = false, length = 150)
    private String itemNome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(name = "lido_subadmin", nullable = false)
    private Boolean lidoSubadmin = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_id", nullable = false)
    private Conta conta;

    public LogExclusao() {}

    public LogExclusao(String entidade, String itemNome, Usuario usuario, Conta conta) {
        this.entidade = entidade;
        this.itemNome = itemNome;
        this.usuario = usuario;
        this.conta = conta;
        this.dataHora = LocalDateTime.now();
        this.lidoSubadmin = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEntidade() { return entidade; }
    public void setEntidade(String entidade) { this.entidade = entidade; }
    public String getItemNome() { return itemNome; }
    public void setItemNome(String itemNome) { this.itemNome = itemNome; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public Boolean getLidoSubadmin() { return lidoSubadmin; }
    public void setLidoSubadmin(Boolean lidoSubadmin) { this.lidoSubadmin = lidoSubadmin; }
    public Conta getConta() { return conta; }
    public void setConta(Conta conta) { this.conta = conta; }
}
