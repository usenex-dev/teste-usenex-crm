package com.usenex.crm.dto;

public class RelatorioSegmentoDTO {
    private Long segmentoId;
    private String segmentoNome;
    private long totalContas;
    private long contasAtivas;
    private long contasInativas;
    private long totalCobrancasPix;

    public RelatorioSegmentoDTO(Long segmentoId, String segmentoNome, long totalContas,
                                long contasAtivas, long contasInativas, long totalCobrancasPix) {
        this.segmentoId = segmentoId;
        this.segmentoNome = segmentoNome;
        this.totalContas = totalContas;
        this.contasAtivas = contasAtivas;
        this.contasInativas = contasInativas;
        this.totalCobrancasPix = totalCobrancasPix;
    }

    public Long getSegmentoId() { return segmentoId; }
    public String getSegmentoNome() { return segmentoNome; }
    public long getTotalContas() { return totalContas; }
    public long getContasAtivas() { return contasAtivas; }
    public long getContasInativas() { return contasInativas; }
    public long getTotalCobrancasPix() { return totalCobrancasPix; }
}
