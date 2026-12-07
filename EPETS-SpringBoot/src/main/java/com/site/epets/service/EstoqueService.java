package com.site.epets.service;

import com.site.epets.dto.Dtos.MovimentacaoRequest;
import com.site.epets.exception.NaoEncontradoException;
import com.site.epets.exception.RegraNegocioException;
import com.site.epets.model.Movimentacao;
import com.site.epets.model.Produto;
import com.site.epets.model.TipoMovimentacao;
import com.site.epets.repository.MovimentacaoRepository;
import com.site.epets.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstoqueService {
    private final MovimentacaoRepository movimentacoes;
    private final ProdutoRepository produtos;

    public EstoqueService(MovimentacaoRepository movimentacoes, ProdutoRepository produtos) {
        this.movimentacoes = movimentacoes;
        this.produtos = produtos;
    }

    public List<Movimentacao> listar() {
        return movimentacoes.findAllByOrderByCriadoEmDesc();
    }

    @Transactional
    public Movimentacao registrar(MovimentacaoRequest req) {
        Produto p = produtos.findByIdAndAtivoTrue(req.productId())
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
        String motivo = req.reason() == null || req.reason().isBlank() ? "—" : req.reason().trim();
        return registrar(p, req.type(), req.quantity(), motivo);
    }

    @Transactional
    public Movimentacao registrar(Produto p, TipoMovimentacao tipo, int quantidade, String motivo) {
        if (quantidade < 0 || (tipo != TipoMovimentacao.AJUSTE && quantidade == 0)) {
            throw new RegraNegocioException("Informe uma quantidade válida.");
        }
        switch (tipo) {
            case ENTRADA -> p.somarEstoque(quantidade);
            case SAIDA -> p.baixarEstoque(quantidade);
            case AJUSTE -> p.setEstoque(quantidade);
        }
        return movimentacoes.save(new Movimentacao(p, tipo, quantidade, motivo));
    }
}
