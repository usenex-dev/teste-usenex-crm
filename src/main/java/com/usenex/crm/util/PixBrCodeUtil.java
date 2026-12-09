package com.usenex.crm.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;

public final class PixBrCodeUtil {

    private PixBrCodeUtil() {
    }

    public static String sanitizarChavePix(String chave) {
        if (chave == null) return "";
        String limpa = chave.trim();
        if (limpa.contains("@") || limpa.matches("^[0-9a-fA-F-]{36}$")) {
            return limpa.toLowerCase();
        }
        String apenasDigitos = limpa.replaceAll("\\D", "");
        if (apenasDigitos.length() == 10 || apenasDigitos.length() == 11) {
            if (!limpa.startsWith("+")) {
                return "+55" + apenasDigitos;
            }
            return "+" + apenasDigitos;
        }
        return apenasDigitos;
    }

    public static String gerarPayloadEstático(String chavePix, String nomeRecebedor, String cidadeRecebedor,
                                              BigDecimal valor, String txId) {
        String chaveFormatada = sanitizarChavePix(chavePix);
        String nome = sanitizar(nomeRecebedor, 25);
        String cidade = sanitizar(cidadeRecebedor, 15);
        String tx = "***";

        String merchantAccountInfo = formatarCampo("00", "br.gov.bcb.pix")
                + formatarCampo("01", chaveFormatada);

        StringBuilder payload = new StringBuilder();
        payload.append(formatarCampo("00", "01"));
        payload.append(formatarCampo("26", merchantAccountInfo));
        payload.append(formatarCampo("52", "0000"));
        payload.append(formatarCampo("53", "986"));

        if (valor != null && valor.compareTo(BigDecimal.ZERO) > 0) {
            String valorStr = valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
            payload.append(formatarCampo("54", valorStr));
        }

        payload.append(formatarCampo("58", "BR"));
        payload.append(formatarCampo("59", nome));
        payload.append(formatarCampo("60", cidade));
        payload.append(formatarCampo("62", formatarCampo("05", tx)));
        payload.append("6304");

        String crc = calcularCrc16(payload.toString());
        return payload.append(crc).toString();
    }

    private static String formatarCampo(String id, String valor) {
        return id + String.format("%02d", valor.length()) + valor;
    }

    private static String sanitizar(String texto, int max) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .trim()
                .toUpperCase();
        return semAcento.length() > max ? semAcento.substring(0, max) : semAcento;
    }

    private static String calcularCrc16(String payload) {
        int crc = 0xFFFF;
        for (int i = 0; i < payload.length(); i++) {
            crc ^= (payload.charAt(i) << 8);
            for (int j = 0; j < 8; j++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ 0x1021;
                } else {
                    crc <<= 1;
                }
                crc &= 0xFFFF;
            }
        }
        return String.format("%04X", crc);
    }
}
