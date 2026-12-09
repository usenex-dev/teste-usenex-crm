package com.usenex.crm.model.enums;

public enum UnidadeMedidaServico {
    UND("Por Unidade / Serviço"),
    POR_DIA("Por Dia"),
    POR_HORA("Por Hora");

    private final String descricao;

    UnidadeMedidaServico(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
