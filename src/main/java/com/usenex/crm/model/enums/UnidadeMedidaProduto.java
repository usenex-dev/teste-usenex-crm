package com.usenex.crm.model.enums;

public enum UnidadeMedidaProduto {
    KG("Quilograma (kg)"),
    ML("Mililitro (ml)"),
    UND("Unidade (und)"),
    CM("Centímetro (cm)"),
    M("Metro (m)"),
    G("Grama (g)"),
    L("Litro (l)");

    private final String descricao;

    UnidadeMedidaProduto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
