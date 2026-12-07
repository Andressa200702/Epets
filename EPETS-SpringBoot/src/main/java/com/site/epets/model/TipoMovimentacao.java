package com.site.epets.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.text.Normalizer;

public enum TipoMovimentacao {
    ENTRADA("Entrada"),
    SAIDA("Saída"),
    AJUSTE("Ajuste");

    private final String rotulo;

    TipoMovimentacao(String rotulo) {
        this.rotulo = rotulo;
    }

    @JsonValue
    public String getRotulo() {
        return rotulo;
    }

    @JsonCreator
    public static TipoMovimentacao de(String valor) {
        if (valor == null) return null;
        String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "").trim().toUpperCase();
        return switch (semAcento) {
            case "ENTRADA" -> ENTRADA;
            case "SAIDA" -> SAIDA;
            case "AJUSTE" -> AJUSTE;
            default -> throw new IllegalArgumentException("Tipo de movimentação inválido: use Entrada, Saída ou Ajuste.");
        };
    }
}
