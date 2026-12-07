package com.site.epets.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum FormaPagamento {
    CREDITO("cartao"),
    DINHEIRO("dinheiro"),
    PIX("pix");

    private final String json;

    FormaPagamento(String json) {
        this.json = json;
    }

    @JsonValue
    public String json() {
        return json;
    }

    public boolean cartao() {
        return this == CREDITO;
    }

    @JsonCreator
    public static FormaPagamento de(String valor) {
        if (valor == null) return null;
        return switch (valor.trim().toUpperCase()) {
            case "CARTAO", "CARTÃO", "CREDITO", "CRÉDITO" -> CREDITO;
            case "DINHEIRO" -> DINHEIRO;
            case "PIX" -> PIX;
            default -> throw new IllegalArgumentException("Forma de pagamento inválida: use \"pix\", \"cartao\" ou \"dinheiro\".");
        };
    }
}
