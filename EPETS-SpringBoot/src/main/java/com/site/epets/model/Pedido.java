package com.site.epets.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
@Getter
@Setter
@NoArgsConstructor
public class Pedido implements Persistable<String> {
    @Id
    @Column(length = 20)
    private String codigo;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    @Column(length = 120) private String nome;
    @Column(length = 14)  private String cpf;
    @Column(length = 120) private String email;
    @Column(length = 20)  private String celular;

    @Column(length = 9)   private String cep;
    @Column(length = 150) private String rua;
    @Column(length = 10)  private String numero;
    @Column(length = 80)  private String complemento;
    @Column(length = 80)  private String bairro;
    @Column(length = 80)  private String cidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModoEntrega modoEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormaPagamento formaPagamento;

    @Column(nullable = false)
    private int parcelas = 1;

    @Column(length = 4)
    private String cartaoFinal;

    @Column(length = 30)
    private String cupom;

    @Column(precision = 10, scale = 2) private BigDecimal subtotal;
    @Column(precision = 10, scale = 2) private BigDecimal desconto;
    @Column(precision = 10, scale = 2) private BigDecimal frete;
    @Column(precision = 10, scale = 2) private BigDecimal total;
    @Column(precision = 10, scale = 2) private BigDecimal trocoPara;
    @Column(precision = 10, scale = 2) private BigDecimal troco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status = StatusPedido.RECEBIDO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemPedido> itens = new ArrayList<>();

    @Transient
    private boolean novo = true;

    @Override
    public String getId() {
        return codigo;
    }

    @Override
    public boolean isNew() {
        return novo;
    }

    @PostLoad
    @PostPersist
    private void marcarComoSalvo() {
        this.novo = false;
    }

    public Pedido(String codigo, ModoEntrega modoEntrega, FormaPagamento formaPagamento) {
        this.codigo = codigo;
        this.modoEntrega = modoEntrega;
        this.formaPagamento = formaPagamento;
        this.criadoEm = LocalDateTime.now();
        this.status = StatusPedido.RECEBIDO;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        itens.add(new ItemPedido(this, produto, quantidade));
    }

    public void avancarStatus() {
        this.status = status.proximo();
    }
}
