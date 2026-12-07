package com.site.epets.service;

import com.site.epets.dto.Dtos.ProdutoRequest;
import com.site.epets.exception.NaoEncontradoException;
import com.site.epets.model.Produto;
import com.site.epets.model.TipoMovimentacao;
import com.site.epets.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

@Service
public class ProdutoService {
    private final ProdutoRepository repositorio;
    private final EstoqueService estoque;

    public ProdutoService(ProdutoRepository repositorio, EstoqueService estoque) {
        this.repositorio = repositorio;
        this.estoque = estoque;
    }

    public List<Produto> listar(List<String> pets, List<String> categorias, List<String> marcas, List<String> fases,
                                List<String> faixasPreco, String busca, String ordem) {
        Predicate<Produto> filtro = p -> true;

        if (temValor(pets)) {
            filtro = filtro.and(p -> pets.stream().anyMatch(v -> v.equalsIgnoreCase(p.getEspecie())));
        }
        if (temValor(categorias)) {
            filtro = filtro.and(p -> categorias.stream().anyMatch(v -> v.equalsIgnoreCase(p.getCategoria())));
        }
        if (temValor(marcas)) {
            filtro = filtro.and(p -> marcas.stream().anyMatch(v -> v.equalsIgnoreCase(p.getMarca())));
        }
        if (temValor(fases)) {
            filtro = filtro.and(p -> fases.stream().anyMatch(v -> v.equalsIgnoreCase(p.getFase())));
        }
        if (temValor(faixasPreco)) {
            filtro = filtro.and(p -> faixasPreco.stream().anyMatch(f -> naFaixa(p.getPreco(), f)));
        }
        if (busca != null && !busca.isBlank()) {
            String termo = normalizar(busca);
            filtro = filtro.and(p -> normalizar(String.join(" ", texto(p.getNome()), texto(p.getMarca()),
                    texto(p.getEspecie()), texto(p.getCategoria()), texto(p.getDetalhe()))).contains(termo));
        }

        return repositorio.findByAtivoTrueOrderByNome().stream()
                .filter(filtro)
                .sorted(ordenacao(ordem))
                .toList();
    }

    public List<Produto> sugestoes(String termo) {
        if (termo == null || termo.isBlank()) return List.of();
        return listar(null, null, null, null, null, termo, null).stream().limit(5).toList();
    }

    public Produto buscar(String id) {
        return repositorio.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado: " + id));
    }

    @Transactional
    public Produto criar(ProdutoRequest req) {
        Produto p = new Produto();
        p.setId(novoId(req.name()));
        preencher(p, req);
        p.setEstoque(0);
        p = repositorio.save(p);

        int inicial = req.stock() == null ? 0 : req.stock();
        if (inicial > 0) {
            estoque.registrar(p, TipoMovimentacao.ENTRADA, inicial, "Estoque inicial");
        }
        return p;
    }

    @Transactional
    public Produto atualizar(String id, ProdutoRequest req) {
        Produto p = buscar(id);
        preencher(p, req);
        if (req.stock() != null && req.stock() != p.getEstoque()) {
            estoque.registrar(p, TipoMovimentacao.AJUSTE, req.stock(), "Ajuste pelo cadastro do produto");
        }
        return p;
    }

    @Transactional
    public void remover(String id) {
        buscar(id).setAtivo(false);
    }

    private void preencher(Produto p, ProdutoRequest req) {
        p.setNome(req.name().trim());
        p.setMarca(limpar(req.brand()));
        p.setEspecie(req.pet().trim());
        p.setCategoria(req.category().trim());
        p.setFase(limpar(req.fase()));
        p.setDetalhe(limpar(req.detail()));
        p.setDescricao(limpar(req.description()));
        p.setPreco(req.price());
        p.setCusto(req.cost() == null ? BigDecimal.ZERO : req.cost());
        p.setEstoqueMinimo(req.minStock() == null ? 6 : req.minStock());
        p.setImagem(req.image() == null || req.image().isBlank() ? "img/sem-foto.jpg" : req.image().trim());
        p.setDestaque(Boolean.TRUE.equals(req.featured()));
    }

    private String novoId(String nome) {
        String base = slug(nome);
        if (base.isEmpty()) base = "produto";
        if (base.length() > 55) base = base.substring(0, 55);
        String id = base;
        int n = 2;
        while (repositorio.existsById(id)) {
            id = base + "-" + n++;
        }
        return id;
    }

    static String slug(String s) {
        return normalizar(s).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private boolean naFaixa(BigDecimal preco, String faixa) {
        String f = normalizar(faixa).replaceAll("[^a-z0-9]", "");
        if (f.startsWith("ate")) return preco.compareTo(BigDecimal.valueOf(50)) <= 0;
        if (f.startsWith("acima")) return preco.compareTo(BigDecimal.valueOf(100)) > 0;
        if (f.contains("50") && f.contains("100")) {
            return preco.compareTo(BigDecimal.valueOf(50)) > 0 && preco.compareTo(BigDecimal.valueOf(100)) <= 0;
        }
        return true;
    }

    private Comparator<Produto> ordenacao(String ordem) {
        if (ordem == null) ordem = "relevancia";
        return switch (ordem) {
            case "menor-preco" -> Comparator.comparing(Produto::getPreco);
            case "maior-preco" -> Comparator.comparing(Produto::getPreco).reversed();
            case "nome" -> Comparator.comparing(Produto::getNome, String.CASE_INSENSITIVE_ORDER);
            default -> (a, b) -> 0;
        };
    }

    private static boolean temValor(List<String> lista) {
        return lista != null && !lista.isEmpty();
    }

    private static String texto(String s) {
        return s == null ? "" : s;
    }

    private static String limpar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    static String normalizar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
