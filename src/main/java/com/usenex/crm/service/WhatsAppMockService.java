package com.usenex.crm.service;

import com.usenex.crm.dto.DisparoWhatsAppDTO;
import com.usenex.crm.model.Cliente;
import com.usenex.crm.model.Promocao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class WhatsAppMockService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppMockService.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public List<DisparoWhatsAppDTO> dispararPromocao(Promocao promocao, List<Cliente> clientes, String linkCatalogo) {
        List<DisparoWhatsAppDTO> resultados = new ArrayList<>();

        for (Cliente cliente : clientes) {
            // Filtro rigoroso de Opt-in (RF17)
            if (!Boolean.TRUE.equals(cliente.getReceberPromocao())) {
                continue;
            }

            String telefone = cliente.getTelefone().replaceAll("\\D", "");
            if (telefone.length() == 10 || telefone.length() == 11) {
                telefone = "55" + telefone;
            }

            String mensagem = String.format(
                    "Olá, %s! 🚀 Confira a nossa promoção especial '%s' com %s%% de desconto na %s! Válida até %s. Acesse nosso catálogo digital completo: %s",
                    cliente.getNome(),
                    promocao.getNome(),
                    promocao.getDesconto().stripTrailingZeros().toPlainString(),
                    promocao.getConta().getNome(),
                    promocao.getPrazo().format(DATE_FMT),
                    linkCatalogo
            );

            log.info("----------------------------------------------------------------------");
            log.info(" [WHATSAPP MOCK] Destinatário: {} ({})", cliente.getNome(), telefone);
            log.info(" [WHATSAPP MOCK] Mensagem: {}", mensagem);
            log.info("----------------------------------------------------------------------");

            String urlEncoded = URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
            String linkWhatsAppWeb = "https://wa.me/" + telefone + "?text=" + urlEncoded;

            resultados.add(new DisparoWhatsAppDTO(cliente.getNome(), cliente.getTelefone(), linkWhatsAppWeb, "Simulado com Sucesso"));
        }

        return resultados;
    }
}
