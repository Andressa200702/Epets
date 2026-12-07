package com.site.epets.controller;

import com.site.epets.dto.Dtos.ProdutoResponse;
import com.site.epets.service.ProdutoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    private final ProdutoService servico;

    public ProdutoController(ProdutoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) List<String> pet,
                                        @RequestParam(required = false) List<String> cat,
                                        @RequestParam(required = false) List<String> marca,
                                        @RequestParam(required = false) List<String> fase,
                                        @RequestParam(required = false) List<String> preco,
                                        @RequestParam(required = false) String q,
                                        @RequestParam(required = false, defaultValue = "relevancia") String ordem) {
        return servico.listar(pet, cat, marca, fase, preco, q, ordem).stream()
                .map(ProdutoResponse::publico).toList();
    }

    @GetMapping("/sugestoes")
    public List<ProdutoResponse> sugestoes(@RequestParam String q) {
        return servico.sugestoes(q).stream().map(ProdutoResponse::publico).toList();
    }

    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable String id) {
        return ProdutoResponse.publico(servico.buscar(id));
    }
}
