package com.usenex.crm.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracao_pix_master")
public class ConfiguracaoPixMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A chave PIX é obrigatória.")
    @Size(max = 150)
    @Column(name = "chave_pix", nullable = false, length = 150)
    private String chavePix;

    @NotBlank(message = "O nome do recebedor é obrigatório.")
    @Size(max = 25, message = "O nome do recebedor deve ter no máximo 25 caracteres (padrão Banco Central).")
    @Column(name = "nome_recebedor", nullable = false, length = 25)
    private String nomeRecebedor;

    @NotBlank(message = "A cidade do recebedor é obrigatória.")
    @Size(max = 15, message = "A cidade deve ter no máximo 15 caracteres (padrão Banco Central).")
    @Column(name = "cidade_recebedor", nullable = false, length = 15)
    private String cidadeRecebedor;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getChavePix() { return chavePix; }
    public void setChavePix(String chavePix) { this.chavePix = chavePix; }

    public String getNomeRecebedor() { return nomeRecebedor; }
    public void setNomeRecebedor(String nomeRecebedor) { this.nomeRecebedor = nomeRecebedor; }

    public String getCidadeRecebedor() { return cidadeRecebedor; }
    public void setCidadeRecebedor(String cidadeRecebedor) { this.cidadeRecebedor = cidadeRecebedor; }

    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}
