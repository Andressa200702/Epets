package com.site.epets.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ModoEntrega {
    ENTREGA,
    RETIRADA;

    @JsonValue
    public String json() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static ModoEntrega de(String valor) {
        if (valor == null) return null;
        return switch (valor.trim().toUpperCase()) {
            case "ENTREGA" -> ENTREGA;
            case "RETIRADA" -> RETIRADA;
            default -> throw new IllegalArgumentException("Modo de entrega inválido: use \"entrega\" ou \"retirada\".");
        };
    }
}
