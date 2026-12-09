package com.usenex.crm.controller;

import com.usenex.crm.service.SmsMockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/otp")
public class OtpApiController {

    private final SmsMockService smsMockService;

    public OtpApiController(SmsMockService smsMockService) {
        this.smsMockService = smsMockService;
    }

    @PostMapping("/enviar")
    public ResponseEntity<?> enviarCodigo(@RequestBody Map<String, String> payload) {
        String telefone = payload.get("telefone");
        if (telefone == null || telefone.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("sucesso", false, "mensagem", "Telefone não informado."));
        }
        String codigoGerado = smsMockService.enviarCodigoOtp(telefone);
        return ResponseEntity.ok(Map.of(
                "sucesso", true,
                "mensagem", "Código SMS enviado com sucesso (verifique no console do IntelliJ).",
                "codigoSimulado", codigoGerado
        ));
    }

    @PostMapping("/validar")
    public ResponseEntity<?> validarCodigo(@RequestBody Map<String, String> payload) {
        String telefone = payload.get("telefone");
        String codigo = payload.get("codigo");
        boolean valido = smsMockService.validarCodigoOtp(telefone, codigo);
        if (valido) {
            return ResponseEntity.ok(Map.of("sucesso", true, "mensagem", "Telefone validado com sucesso!"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("sucesso", false, "mensagem", "Código incorreto ou expirado."));
        }
    }
}
