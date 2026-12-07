package com.site.epets.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Papel {
    ADMIN,
    CLIENTE;

    @JsonValue
    public String json() {
        return name().toLowerCase();
    }
}
