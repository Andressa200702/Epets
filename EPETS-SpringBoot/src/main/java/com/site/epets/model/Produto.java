package com.site.epets.model;

import com.site.epets.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
@Getter
@Setter
@NoArgsConstructor
public class Produto {
    @Id
    @Column(length = 60)
    private String id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 60)
    private String marca;

    @Column(length = 40)
    private String especie;

    @Column(length = 20)
    private String fase;

    @Column(length = 40)
    private String categoria;

    @Column(length = 120)
    private String detalhe;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal custo = BigDecimal.ZERO;

    @Column(nullable = false)
    private int estoque;

    @Column(nullable = false)
    private int estoqueMinimo = 6;

    @Column(length = 200)
    private String imagem;

    @Column(nullable = false)
    private boolean destaque;

    @Column(nullable = false)
    private boolean ativo = true;

    public void baixarEstoque(int quantidade) {
        if (quantidade > estoque) {
            throw new RegraNegocioException("Estoque insuficiente para " + nome + " (disponível: " + estoque + ").");
        }
        estoque -= quantidade;
    }

    public void somarEstoque(int quantidade) {
        estoque += quantidade;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Produto outro && id != null && id.equals(outro.id));
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}
