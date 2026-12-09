package com.usenex.crm.model.enums;

public enum TipoItemVenda {
    PRODUTO("Produto"),
    SERVICO("Serviço");

    private final String descricao;

    TipoItemVenda(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
