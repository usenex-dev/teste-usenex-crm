package com.usenex.crm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "permissao_funcionario", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"funcionario_id", "codigo_funcionalidade"})
})
public class PermissaoFuncionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Funcionario funcionario;

    @Column(name = "codigo_funcionalidade", nullable = false, length = 60)
    private String codigoFuncionalidade;

    @Column(nullable = false)
    private Boolean habilitado = false;

    public PermissaoFuncionario() {}

    public PermissaoFuncionario(Funcionario funcionario, String codigoFuncionalidade, Boolean habilitado) {
        this.funcionario = funcionario;
        this.codigoFuncionalidade = codigoFuncionalidade;
        this.habilitado = habilitado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }
    public String getCodigoFuncionalidade() { return codigoFuncionalidade; }
    public void setCodigoFuncionalidade(String codigoFuncionalidade) { this.codigoFuncionalidade = codigoFuncionalidade; }
    public Boolean getHabilitado() { return habilitado; }
    public void setHabilitado(Boolean habilitado) { this.habilitado = habilitado; }
}
