package com.usenex.crm.dto;

public class DisparoWhatsAppDTO {
    private String clienteNome;
    private String telefone;
    private String linkWhatsAppWeb;
    private String statusEnvio;

    public DisparoWhatsAppDTO(String clienteNome, String telefone, String linkWhatsAppWeb, String statusEnvio) {
        this.clienteNome = clienteNome;
        this.telefone = telefone;
        this.linkWhatsAppWeb = linkWhatsAppWeb;
        this.statusEnvio = statusEnvio;
    }

    public String getClienteNome() { return clienteNome; }
    public String getTelefone() { return telefone; }
    public String getLinkWhatsAppWeb() { return linkWhatsAppWeb; }
    public String getStatusEnvio() { return statusEnvio; }
}
