package com.site.epets.controller;

import com.site.epets.auth.UsuarioLogado;
import com.site.epets.dto.Dtos.PedidoRequest;
import com.site.epets.dto.Dtos.PedidoResponse;
import com.site.epets.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService servico;

    public PedidoController(PedidoService servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest req,
                                                @AuthenticationPrincipal UsuarioLogado usuario) {
        PedidoResponse resposta = PedidoResponse.de(servico.criar(req, usuario));
        return ResponseEntity.created(URI.create("/api/pedidos/" + resposta.id())).body(resposta);
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return servico.listar().stream().map(PedidoResponse::de).toList();
    }

    @GetMapping("/meus")
    public List<PedidoResponse> meus(@AuthenticationPrincipal UsuarioLogado usuario) {
        return servico.doCliente(usuario).stream().map(PedidoResponse::de).toList();
    }

    @GetMapping("/{codigo}")
    public PedidoResponse buscar(@PathVariable String codigo) {
        return PedidoResponse.de(servico.buscar(codigo));
    }

    @PatchMapping("/{codigo}/status")
    public PedidoResponse avancarStatus(@PathVariable String codigo) {
        return PedidoResponse.de(servico.avancarStatus(codigo));
    }
}
