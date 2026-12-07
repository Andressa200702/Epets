package com.site.epets.config.security;

import com.site.epets.auth.UsuarioLogado;
import com.site.epets.model.Papel;
import com.site.epets.repository.AdminRepository;
import com.site.epets.repository.ClienteRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

public class SecurityFilter extends OncePerRequestFilter {
    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService;
    private final AdminRepository admins;
    private final ClienteRepository clientes;

    public SecurityFilter(TokenService tokenService, AdminRepository admins, ClienteRepository clientes) {
        this.tokenService = tokenService;
        this.admins = admins;
        this.clientes = clientes;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = recuperarToken(request);
        if (token != null) {
            tokenService.validar(token)
                    .flatMap(this::carregar)
                    .ifPresent(u -> SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(u, null, u.authorities())));
        }

        chain.doFilter(request, response);
    }

    private Optional<UsuarioLogado> carregar(TokenService.DadosToken dados) {
        if (dados.papel() == Papel.ADMIN) {
            return admins.findById(dados.id())
                    .map(a -> new UsuarioLogado(a.getId(), a.getNome(), a.getEmail(), Papel.ADMIN));
        }
        return clientes.findById(dados.id())
                .map(c -> new UsuarioLogado(c.getId(), c.getNome(), c.getEmail(), Papel.CLIENTE));
    }

    private String recuperarToken(HttpServletRequest request) {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            String token = cabecalho.substring(PREFIXO.length()).trim();
            return token.isEmpty() ? null : token;
        }
        return null;
    }
}
