package com.site.epets.controller;

import com.site.epets.dto.Dtos.MovimentacaoRequest;
import com.site.epets.dto.Dtos.MovimentacaoResponse;
import com.site.epets.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/movimentacoes")
public class MovimentacaoController {
    private final EstoqueService estoque;

    public MovimentacaoController(EstoqueService estoque) {
        this.estoque = estoque;
    }

    @GetMapping
    public List<MovimentacaoResponse> listar() {
        return estoque.listar().stream().map(MovimentacaoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse registrar(@Valid @RequestBody MovimentacaoRequest req) {
        return MovimentacaoResponse.de(estoque.registrar(req));
    }
}
