package com.usenex.crm.service;

import com.usenex.crm.model.CobrancaPix;
import com.usenex.crm.model.ConfiguracaoPixMaster;
import com.usenex.crm.model.Conta;
import com.usenex.crm.model.enums.StatusCobrancaPix;
import com.usenex.crm.repository.CobrancaPixRepository;
import com.usenex.crm.repository.ConfiguracaoPixMasterRepository;
import com.usenex.crm.repository.ContaRepository;
import com.usenex.crm.util.PixBrCodeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CobrancaPixService {

    private final ConfiguracaoPixMasterRepository configRepository;
    private final CobrancaPixRepository cobrancaRepository;
    private final ContaRepository contaRepository;

    public CobrancaPixService(ConfiguracaoPixMasterRepository configRepository,
                              CobrancaPixRepository cobrancaRepository,
                              ContaRepository contaRepository) {
        this.configRepository = configRepository;
        this.cobrancaRepository = cobrancaRepository;
        this.contaRepository = contaRepository;
    }

    public ConfiguracaoPixMaster obterConfiguracao() {
        return configRepository.findFirstByOrderByIdAsc().orElse(new ConfiguracaoPixMaster());
    }

    @Transactional
    public ConfiguracaoPixMaster salvarConfiguracao(ConfiguracaoPixMaster dados) {
        ConfiguracaoPixMaster config = configRepository.findFirstByOrderByIdAsc()
                .orElse(new ConfiguracaoPixMaster());
        config.setChavePix(dados.getChavePix().trim());
        config.setNomeRecebedor(dados.getNomeRecebedor().trim());
        config.setCidadeRecebedor(dados.getCidadeRecebedor().trim());
        config.setAtualizadoEm(LocalDateTime.now());
        return configRepository.save(config);
    }

    public List<CobrancaPix> listarCobrancas() {
        return cobrancaRepository.findAllComConta();
    }

    public Optional<CobrancaPix> buscarPorCodigoPublico(String codigoPublico) {
        return cobrancaRepository.findByCodigoPublicoComConta(codigoPublico);
    }

    @Transactional
    public CobrancaPix gerarCobranca(Long contaId, BigDecimal valor, String baseUrl) {
        ConfiguracaoPixMaster config = configRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("Configure sua Chave PIX na aba 'Configuração PIX' antes de gerar cobranças."));

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da cobrança deve ser maior que zero.");
        }

        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta selecionada não encontrada."));

        String codigoPublico = UUID.randomUUID().toString();
        String txId = "UNX" + codigoPublico.substring(0, 8).toUpperCase();

        String payload = PixBrCodeUtil.gerarPayloadEstático(
                config.getChavePix(),
                config.getNomeRecebedor(),
                config.getCidadeRecebedor(),
                valor,
                txId
        );

        String link = baseUrl + "/pix/cobranca/" + codigoPublico;

        CobrancaPix cobranca = new CobrancaPix();
        cobranca.setCodigoPublico(codigoPublico);
        cobranca.setConta(conta);
        cobranca.setValor(valor);
        cobranca.setChavePix(config.getChavePix());
        cobranca.setQrCodePayload(payload);
        cobranca.setLinkPagamento(link);
        cobranca.setStatus(StatusCobrancaPix.PENDENTE);
        cobranca.setDataCriacao(LocalDateTime.now());

        return cobrancaRepository.save(cobranca);
    }

    @Transactional
    public void atualizarStatus(Long id, StatusCobrancaPix novoStatus) {
        CobrancaPix cobranca = cobrancaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cobrança não encontrada."));
        cobranca.setStatus(novoStatus);
        cobrancaRepository.save(cobranca);
    }
}
