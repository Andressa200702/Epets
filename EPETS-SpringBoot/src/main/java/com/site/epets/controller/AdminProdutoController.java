package com.site.epets.controller;

import com.site.epets.dto.Dtos.ProdutoRequest;
import com.site.epets.dto.Dtos.ProdutoResponse;
import com.site.epets.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/produtos")
public class AdminProdutoController {
    private final ProdutoService servico;

    public AdminProdutoController(ProdutoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ProdutoResponse> listar() {
        return servico.listar(null, null, null, null, null, null, "nome").stream()
                .map(ProdutoResponse::completo).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse criar(@Valid @RequestBody ProdutoRequest req) {
        return ProdutoResponse.completo(servico.criar(req));
    }

    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable String id, @Valid @RequestBody ProdutoRequest req) {
        return ProdutoResponse.completo(servico.atualizar(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) {
        servico.remover(id);
    }
}
