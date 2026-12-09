package com.usenex.crm.util;

import java.util.regex.Pattern;

public final class ValidadorSenhaUtil {

    // Minimo 8 caracteres, 1 maiuscula, 1 minuscula, 1 numero e 1 caractere especial
    private static final Pattern SENHA_FORTE_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$"
    );

    private ValidadorSenhaUtil() {
    }

    public static boolean isSenhaForte(String senha) {
        return senha != null && SENHA_FORTE_PATTERN.matcher(senha).matches();
    }
}
