package com.usenex.crm.model.enums;

public enum TipoDisparoPromocao {
    VALIDADE("Por Vencimento Próximo"),
    SELECAO("Por Seleção Manual");

    private final String descricao;

    TipoDisparoPromocao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
