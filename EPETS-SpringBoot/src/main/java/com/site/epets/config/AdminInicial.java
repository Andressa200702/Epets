package com.site.epets.config;

import com.site.epets.model.Admin;
import com.site.epets.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInicial implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final AdminRepository repository;
    private final PasswordEncoder encoder;
    private final String nome;
    private final String email;
    private final String senha;

    public AdminInicial(AdminRepository repository, PasswordEncoder encoder,
                        @Value("${epets.admin.nome:Equipe EPETS}") String nome,
                        @Value("${epets.admin.email:admin@epets.com.br}") String email,
                        @Value("${epets.admin.senha:}") String senha) {
        this.repository = repository;
        this.encoder = encoder;
        this.nome = nome.trim();
        this.email = email.trim().toLowerCase();
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        if (senha == null || senha.length() < 8) {
            log.warn("Nenhum administrador cadastrado e ADMIN_SENHA ausente ou com menos de 8 caracteres: "
                    + "ninguém vai conseguir entrar no painel. Defina ADMIN_SENHA no .env e reinicie.");
            return;
        }
        repository.save(new Admin(nome, email, encoder.encode(senha)));
        log.info("Administrador inicial criado: {}", email);
    }
}
