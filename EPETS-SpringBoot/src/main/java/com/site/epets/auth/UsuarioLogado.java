package com.site.epets.auth;

import com.site.epets.model.Papel;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public record UsuarioLogado(Long id, String nome, String email, Papel papel) {
    public List<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + papel.name()));
    }

    public boolean isCliente() {
        return papel == Papel.CLIENTE;
    }
}
