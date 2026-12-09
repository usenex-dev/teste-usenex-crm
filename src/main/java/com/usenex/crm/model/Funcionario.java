package com.usenex.crm.model;

import com.usenex.crm.model.enums.FuncaoFuncionario;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "funcionario")
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nome;

    @NotNull(message = "A função é obrigatória.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FuncaoFuncionario funcao;

    @NotBlank(message = "O CPF é obrigatório.")
    @Size(max = 14)
    @Column(nullable = false, length = 14)
    private String cpf;

    @NotBlank(message = "O telefone é obrigatório.")
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String telefone;

    @NotBlank(message = "O e-mail é obrigatório.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "telefone_validado", nullable = false)
    private Boolean telefoneValidado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_id", nullable = false)
    private Conta conta;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @OneToMany(mappedBy = "funcionario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PermissaoFuncionario> permissoes = new ArrayList<>();

    @Column(nullable = false)
    private Boolean ativo = true;

    public Funcionario() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public FuncaoFuncionario getFuncao() { return funcao; }
    public void setFuncao(FuncaoFuncionario funcao) { this.funcao = funcao; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Boolean getTelefoneValidado() { return telefoneValidado; }
    public void setTelefoneValidado(Boolean telefoneValidado) { this.telefoneValidado = telefoneValidado; }
    public Conta getConta() { return conta; }
    public void setConta(Conta conta) { this.conta = conta; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<PermissaoFuncionario> getPermissoes() { return permissoes; }
    public void setPermissoes(List<PermissaoFuncionario> permissoes) { this.permissoes = permissoes; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
