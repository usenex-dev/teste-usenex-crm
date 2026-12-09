package com.usenex.crm.util;

public final class ValidadorDocumentoUtil {

    private ValidadorDocumentoUtil() {
    }

    public static String somenteNumeros(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean isCpfOuCnpjValido(String documento) {
        String numeros = somenteNumeros(documento);
        if (numeros.length() == 11) {
            return isCpfValido(numeros);
        } else if (numeros.length() == 14) {
            return isCnpjValido(numeros);
        }
        return false;
    }

    public static boolean isCpfValido(String cpf) {
        if (cpf == null || cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += (cpf.charAt(i) - '0') * (10 - i);
        }
        int d1 = 11 - (soma % 11);
        d1 = (d1 >= 10) ? 0 : d1;
        if (d1 != (cpf.charAt(9) - '0')) return false;

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += (cpf.charAt(i) - '0') * (11 - i);
        }
        int d2 = 11 - (soma % 11);
        d2 = (d2 >= 10) ? 0 : d2;
        return d2 == (cpf.charAt(10) - '0');
    }

    public static boolean isCnpjValido(String cnpj) {
        if (cnpj == null || cnpj.length() != 14 || cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int soma = 0;
        for (int i = 0; i < 12; i++) {
            soma += (cnpj.charAt(i) - '0') * pesos1[i];
        }
        int resto = soma % 11;
        int d1 = (resto < 2) ? 0 : 11 - resto;
        if (d1 != (cnpj.charAt(12) - '0')) return false;

        soma = 0;
        for (int i = 0; i < 13; i++) {
            soma += (cnpj.charAt(i) - '0') * pesos2[i];
        }
        resto = soma % 11;
        int d2 = (resto < 2) ? 0 : 11 - resto;
        return d2 == (cnpj.charAt(13) - '0');
    }
}
