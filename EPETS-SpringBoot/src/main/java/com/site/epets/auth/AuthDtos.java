package com.site.epets.auth;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.site.epets.model.Papel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Informe o e-mail.") @JsonAlias("login") String email,
            @NotBlank(message = "Informe a senha.") @Size(max = 72, message = "Senha muito longa.")
            @JsonAlias("password") String senha) {
    }

    public record CadastroRequest(
            @NotBlank(message = "Informe o nome.") @Size(min = 3, max = 120, message = "O nome precisa ter de 3 a 120 letras.")
            @Pattern(regexp = "^\\s*(?=(?:[^\\p{L}]*\\p{L}){3})[\\p{L} .'-]+\\s*$",
                    message = "O nome deve ter pelo menos 3 letras e não pode ter números nem símbolos.")
            @JsonAlias("nome") String name,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 255) String email,
            @NotBlank(message = "Informe a senha.") @Size(min = 6, max = 72, message = "A senha precisa ter de 6 a 72 caracteres.")
            @JsonAlias("senha") String password) {
    }

    public record AlterarSenhaRequest(
            @NotBlank(message = "Informe a senha atual.") String atual,
            @NotBlank(message = "Informe a senha nova.") @Size(min = 6, max = 72, message = "A senha nova precisa ter de 6 a 72 caracteres.")
            String nova) {
    }

    public record EsqueciSenhaRequest(
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Informe a senha nova.") @Size(min = 6, max = 72, message = "A senha nova precisa ter de 6 a 72 caracteres.")
            String nova,
            @NotBlank(message = "Confirme a senha nova.") String confirmacao) {
    }

    public record UsuarioResponse(String id, String name, String email, Papel role) {
        public static UsuarioResponse de(UsuarioLogado u) {
            return new UsuarioResponse(String.valueOf(u.id()), u.nome(), u.email(), u.papel());
        }
    }

    public record LoginResponse(String token, String tipo, Instant expiraEm, UsuarioResponse user) {
    }
}
