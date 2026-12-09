package com.usenex.crm.dto;

import com.usenex.crm.model.enums.FormaPagamento;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RegistroVendaDTO {
    private Long clienteId;
    private FormaPagamento formaPagamento = FormaPagamento.PIX;
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal desconto = BigDecimal.ZERO;
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private String loginAutorizador;
    private String senhaAutorizador;
    private List<ItemVendaDTO> itens = new ArrayList<>();

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDesconto() { return desconto; }
    public void setDesconto(BigDecimal desconto) { this.desconto = desconto; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public String getLoginAutorizador() { return loginAutorizador; }
    public void setLoginAutorizador(String loginAutorizador) { this.loginAutorizador = loginAutorizador; }
    public String getSenhaAutorizador() { return senhaAutorizador; }
    public void setSenhaAutorizador(String senhaAutorizador) { this.senhaAutorizador = senhaAutorizador; }
    public List<ItemVendaDTO> getItens() { return itens; }
    public void setItens(List<ItemVendaDTO> itens) { this.itens = itens; }
}
