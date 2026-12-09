package com.usenex.crm.model.enums;

public enum PerfilUsuario {
    ADMIN_MASTER("Administrador Master"),
    SUB_ADMIN("Sub-Administrador"),
    GERENTE("Gerente"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
