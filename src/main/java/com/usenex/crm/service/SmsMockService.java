package com.usenex.crm.service;

import com.usenex.crm.model.CodigoOtp;
import com.usenex.crm.repository.CodigoOtpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class SmsMockService {

    private static final Logger log = LoggerFactory.getLogger(SmsMockService.class);
    private final CodigoOtpRepository otpRepository;
    private final SecureRandom random = new SecureRandom();

    public SmsMockService(CodigoOtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional
    public String enviarCodigoOtp(String telefone) {
        String numLimpo = telefone.replaceAll("\\D", "");
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        LocalDateTime expiracao = LocalDateTime.now().plusMinutes(5);

        CodigoOtp otp = new CodigoOtp(numLimpo, codigo, expiracao);
        otpRepository.save(otp);

        log.info("==========================================================");
        log.info(" [SMS MOCK] Envio de código OTP para {}", numLimpo);
        log.info(" [SMS MOCK] Código de Validação: >>> {} <<< (Válido por 5 minutos)", codigo);
        log.info("==========================================================");

        return codigo;
    }

    @Transactional
    public boolean validarCodigoOtp(String telefone, String codigoDigitado) {
        String numLimpo = telefone.replaceAll("\\D", "");
        return otpRepository.findTopByTelefoneOrderByCriadoEmDesc(numLimpo)
                .map(otp -> {
                    if (otp.getValidado()) return false;
                    if (LocalDateTime.now().isAfter(otp.getExpiracao())) return false;
                    if (otp.getCodigo().equals(codigoDigitado.trim())) {
                        otp.setValidado(true);
                        otpRepository.save(otp);
                        return true;
                    }
                    return false;
                }).orElse(false);
    }
}
