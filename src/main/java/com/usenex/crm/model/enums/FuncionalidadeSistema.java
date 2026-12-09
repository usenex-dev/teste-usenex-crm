package com.usenex.crm.model.enums;

public enum FuncionalidadeSistema {
    GERIR_FUNCIONARIOS("Cadastrar e Gerir Funcionários"),
    ADMINISTRAR_FORNECEDORES("Administrar Fornecedores (CRUD)"),
    ADMINISTRAR_PRODUTOS("Administrar Produtos e Serviços (C/R/U)"),
    DELETAR_PRODUTOS("Deletar Produtos e Serviços (Autorizado + Log)"),
    CONFIGURAR_ALERTAS("Configurar Alertas (Validade / Estoque)"),
    ADMINISTRAR_PROMOCOES("Administrar e Disparar Promoções"),
    REGISTRAR_VENDAS("Registrar e Efetuar Vendas"),
    GERIR_CLIENTES("Gerir Clientes (CRUD)"),
    VISUALIZAR_CATALOGO("Visualizar Cardápio / Catálogo");

    private final String descricao;

    FuncionalidadeSistema(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
