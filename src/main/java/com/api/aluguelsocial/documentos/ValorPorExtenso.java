package com.api.aluguelsocial.documentos;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class ValorPorExtenso {
    private static final String[] UNIDADES = {"zero", "um", "dois", "três", "quatro", "cinco",
            "seis", "sete", "oito", "nove", "dez", "onze", "doze", "treze", "quatorze",
            "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"};
    private static final String[] DEZENAS = {"", "", "vinte", "trinta", "quarenta", "cinquenta",
            "sessenta", "setenta", "oitenta", "noventa"};
    private static final String[] CENTENAS = {"", "cento", "duzentos", "trezentos", "quatrocentos",
            "quinhentos", "seiscentos", "setecentos", "oitocentos", "novecentos"};
    private static final String[] SINGULAR = {"", "mil", "milhão", "bilhão", "trilhão"};
    private static final String[] PLURAL = {"", "mil", "milhões", "bilhões", "trilhões"};

    private ValorPorExtenso() {}

    static String escrever(BigDecimal valor) {
        long centavos = valor.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        if (centavos < 0) throw new IllegalArgumentException("Valor negativo.");
        long reais = centavos / 100;
        int resto = (int) (centavos % 100);
        String principal = reais == 0 ? "" : inteiro(reais) +
                (reais >= 1_000_000 && reais % 1_000_000 == 0 ? " de" : "") +
                (reais == 1 ? " real" : " reais");
        String fracao = resto == 0 ? "" : grupo(resto) + (resto == 1 ? " centavo" : " centavos");
        if (principal.isEmpty() && fracao.isEmpty()) return "zero reais";
        return principal.isEmpty() ? fracao : fracao.isEmpty() ? principal : principal + " e " + fracao;
    }

    private static String inteiro(long numero) {
        String resultado = "";
        int escala = 0;
        while (numero > 0) {
            if (escala >= SINGULAR.length) throw new IllegalArgumentException("Valor acima do limite.");
            int parte = (int) (numero % 1000);
            if (parte != 0) {
                String trecho = escala == 1 && parte == 1 ? "mil" : grupo(parte) +
                        (escala == 0 ? "" : " " + (parte == 1 ? SINGULAR[escala] : PLURAL[escala]));
                String separador = parte < 100 || parte % 100 == 0 ? " e " : ", ";
                resultado = resultado.isEmpty() ? trecho : trecho + separador + resultado;
            }
            numero /= 1000;
            escala++;
        }
        return resultado;
    }

    private static String grupo(int n) {
        if (n < 20) return UNIDADES[n];
        if (n == 100) return "cem";
        if (n < 100) return DEZENAS[n / 10] + (n % 10 == 0 ? "" : " e " + UNIDADES[n % 10]);
        return CENTENAS[n / 100] + (n % 100 == 0 ? "" : " e " + grupo(n % 100));
    }
}
