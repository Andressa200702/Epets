package com.site.epets.config.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.site.epets.auth.UsuarioLogado;
import com.site.epets.model.Papel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class TokenService {
    private static final String EMISSOR = "epets-api";
    private static final String CLAIM_PAPEL = "role";

    private final Algorithm algoritmo;
    private final Duration validade;

    public TokenService(@Value("${api.security.token.secret}") String secret,
                        @Value("${api.security.token.expiration-minutes:120}") long minutosDeValidade) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET não definido (ou com menos de 32 caracteres). Coloque o .env na raiz do projeto, ao lado do pom.xml.");
        }
        this.algoritmo = Algorithm.HMAC256(secret);
        this.validade = Duration.ofMinutes(minutosDeValidade);
    }

    public record TokenEmitido(String token, Instant expiraEm) {
    }

    public record DadosToken(Long id, Papel papel) {
    }

    public TokenEmitido gerar(UsuarioLogado usuario) {
        Instant agora = Instant.now();
        Instant expira = agora.plus(validade);
        try {
            String token = JWT.create()
                    .withIssuer(EMISSOR)
                    .withSubject(String.valueOf(usuario.id()))
                    .withClaim(CLAIM_PAPEL, usuario.papel().name())
                    .withIssuedAt(agora)
                    .withExpiresAt(expira)
                    .sign(algoritmo);
            return new TokenEmitido(token, expira);
        } catch (JWTCreationException e) {
            throw new IllegalStateException("Não foi possível gerar o token.", e);
        }
    }

    public Optional<DadosToken> validar(String token) {
        try {
            DecodedJWT jwt = JWT.require(algoritmo).withIssuer(EMISSOR).build().verify(token);
            return Optional.of(new DadosToken(Long.valueOf(jwt.getSubject()),
                    Papel.valueOf(jwt.getClaim(CLAIM_PAPEL).asString())));
        } catch (JWTVerificationException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }
}
