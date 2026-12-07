package com.site.epets.auth;

import com.site.epets.auth.AuthDtos.*;
import com.site.epets.config.security.TokenService;
import com.site.epets.exception.ConflitoException;
import com.site.epets.exception.CredenciaisInvalidasException;
import com.site.epets.exception.NaoEncontradoException;
import com.site.epets.exception.RegraNegocioException;
import com.site.epets.model.Admin;
import com.site.epets.model.Cliente;
import com.site.epets.model.Papel;
import com.site.epets.repository.AdminRepository;
import com.site.epets.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    private final AdminRepository admins;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    private final String hashFalso;

    public AuthService(AdminRepository admins, ClienteRepository clientes, PasswordEncoder encoder,
                       TokenService tokenService) {
        this.admins = admins;
        this.clientes = clientes;
        this.encoder = encoder;
        this.tokenService = tokenService;
        this.hashFalso = encoder.encode("senha-que-ninguem-usa");
    }

    public LoginResponse entrar(LoginRequest req) {
        String email = normalizar(req.email());

        Optional<Admin> admin = admins.findByEmailIgnoreCase(email);
        if (admin.isPresent()) {
            Admin a = admin.get();
            return conferirEEmitir(req.senha(), a.getSenha(), new UsuarioLogado(a.getId(), a.getNome(), a.getEmail(), Papel.ADMIN));
        }

        Optional<Cliente> cliente = clientes.findByEmailIgnoreCase(email);
        if (cliente.isPresent()) {
            Cliente c = cliente.get();
            return conferirEEmitir(req.senha(), c.getSenha(), new UsuarioLogado(c.getId(), c.getNome(), c.getEmail(), Papel.CLIENTE));
        }

        encoder.matches(req.senha(), hashFalso);
        throw new CredenciaisInvalidasException();
    }

    @Transactional
    public LoginResponse cadastrar(CadastroRequest req) {
        String email = normalizar(req.email());
        if (clientes.existsByEmailIgnoreCase(email) || admins.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Já existe uma conta com esse e-mail.");
        }
        Cliente c = clientes.save(new Cliente(req.name().trim(), email, encoder.encode(req.password())));
        return emitir(new UsuarioLogado(c.getId(), c.getNome(), c.getEmail(), Papel.CLIENTE));
    }

    @Transactional
    public void alterarSenha(UsuarioLogado usuario, AlterarSenhaRequest req) {
        if (req.atual().equals(req.nova())) {
            throw new RegraNegocioException("A senha nova precisa ser diferente da atual.");
        }
        if (usuario.papel() == Papel.ADMIN) {
            Admin a = admins.findById(usuario.id()).orElseThrow(() -> new NaoEncontradoException("Conta não encontrada."));
            conferirSenhaAtual(req.atual(), a.getSenha());
            a.setSenha(encoder.encode(req.nova()));
        } else {
            Cliente c = clientes.findById(usuario.id()).orElseThrow(() -> new NaoEncontradoException("Conta não encontrada."));
            conferirSenhaAtual(req.atual(), c.getSenha());
            c.setSenha(encoder.encode(req.nova()));
        }
    }

    @Transactional
    public void redefinirSenha(EsqueciSenhaRequest req) {
        if (!req.nova().equals(req.confirmacao())) {
            throw new RegraNegocioException("As senhas não conferem.");
        }
        String email = normalizar(req.email());
        if (admins.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("A senha do administrador não pode ser redefinida por aqui.");
        }
        Cliente c = clientes.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NaoEncontradoException("Não encontramos uma conta com esse e-mail."));
        c.setSenha(encoder.encode(req.nova()));
    }

    private LoginResponse conferirEEmitir(String senha, String hash, UsuarioLogado usuario) {
        if (!encoder.matches(senha, hash)) {
            throw new CredenciaisInvalidasException();
        }
        return emitir(usuario);
    }

    private LoginResponse emitir(UsuarioLogado usuario) {
        TokenService.TokenEmitido t = tokenService.gerar(usuario);
        return new LoginResponse(t.token(), "Bearer", t.expiraEm(), UsuarioResponse.de(usuario));
    }

    private void conferirSenhaAtual(String digitada, String hash) {
        if (!encoder.matches(digitada, hash)) {
            throw new RegraNegocioException("A senha atual está incorreta.");
        }
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
