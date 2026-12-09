package com.usenex.crm.model.enums;

public enum FuncaoFuncionario {
    GERENTE("Gerente"),
    VENDEDOR("Vendedor");

    private final String descricao;

    FuncaoFuncionario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
