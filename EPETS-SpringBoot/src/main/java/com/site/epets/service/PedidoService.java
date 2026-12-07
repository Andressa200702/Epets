package com.site.epets.service;

import com.site.epets.auth.UsuarioLogado;
import com.site.epets.dto.Dtos.*;
import com.site.epets.exception.NaoEncontradoException;
import com.site.epets.exception.RegraNegocioException;
import com.site.epets.model.*;
import com.site.epets.repository.ClienteRepository;
import com.site.epets.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {
    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ProdutoService produtos;
    private final EstoqueService estoque;
    private final CalculadoraService calculadora;

    public PedidoService(PedidoRepository pedidos, ClienteRepository clientes, ProdutoService produtos,
                         EstoqueService estoque, CalculadoraService calculadora) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
        this.estoque = estoque;
        this.calculadora = calculadora;
    }

    public ResumoResponse resumir(ResumoRequest req) {
        Map<Produto, Integer> itens = agrupar(req.items());
        BigDecimal subtotal = subtotal(itens);
        BigDecimal desconto = calculadora.desconto(req.cupom(), subtotal);
        BigDecimal frete = calculadora.frete(req.entrega() == null ? ModoEntrega.ENTREGA : req.entrega());
        BigDecimal total = subtotal.subtract(desconto).add(frete).max(BigDecimal.ZERO);
        int unidades = itens.values().stream().mapToInt(Integer::intValue).sum();
        return new ResumoResponse(unidades, subtotal, desconto, frete, total, calculadora.cupomValidoOuNull(req.cupom()));
    }

    @Transactional
    public Pedido criar(PedidoRequest req, UsuarioLogado usuario) {
        Pedido pedido = new Pedido(novoCodigo(), req.entrega(), req.pagamento());

        ClienteDados c = req.customer();
        pedido.setNome(c.nome().trim());
        pedido.setCpf(c.cpf().replaceAll("\\D", ""));
        pedido.setEmail(c.email().trim().toLowerCase());
        pedido.setCelular(c.telefone().trim());
        if (usuario != null && usuario.isCliente()) {
            pedido.setCliente(clientes.findById(usuario.id()).orElse(null));
        }

        if (req.entrega() == ModoEntrega.ENTREGA) {
            Endereco e = req.endereco();
            if (e == null) {
                throw new RegraNegocioException("Informe o endereço de entrega.");
            }
            if (!calculadora.atendeEntregaLocal(e.cep())) {
                throw new RegraNegocioException("CEP fora da área de entrega local. Escolha retirar na loja.");
            }
            pedido.setCep(e.cep().trim());
            pedido.setRua(e.rua().trim());
            pedido.setNumero(e.numero().trim());
            pedido.setComplemento(e.complemento() == null || e.complemento().isBlank() ? null : e.complemento().trim());
            pedido.setBairro(e.bairro().trim());
            pedido.setCidade(e.cidade().trim());
        }

        if (req.pagamento().cartao()) {
            pedido.setParcelas(req.parcelas() == null ? 1 : req.parcelas());
            pedido.setCartaoFinal(req.cartaoFinal());
        }

        Map<Produto, Integer> itens = agrupar(req.items());
        itens.forEach((produto, qtd) -> {
            estoque.registrar(produto, TipoMovimentacao.SAIDA, qtd, "Pedido #" + pedido.getCodigo() + " (loja online)");
            pedido.adicionarItem(produto, qtd);
        });

        BigDecimal subtotal = subtotal(itens);
        BigDecimal desconto = calculadora.desconto(req.cupom(), subtotal);
        BigDecimal frete = calculadora.frete(req.entrega());
        BigDecimal total = subtotal.subtract(desconto).add(frete).max(BigDecimal.ZERO);
        pedido.setSubtotal(subtotal);
        pedido.setDesconto(desconto);
        pedido.setFrete(frete);
        pedido.setTotal(total);
        pedido.setCupom(calculadora.cupomValidoOuNull(req.cupom()));

        if (req.pagamento() == FormaPagamento.DINHEIRO && req.trocoPara() != null) {
            if (req.trocoPara().compareTo(total) < 0) {
                throw new RegraNegocioException("O valor para troco precisa ser maior que o total (R$ " + total + ").");
            }
            pedido.setTrocoPara(req.trocoPara());
            pedido.setTroco(req.trocoPara().subtract(total));
        }

        return pedidos.save(pedido);
    }

    public Pedido buscar(String codigo) {
        return pedidos.findById(codigo.trim().toUpperCase())
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado: " + codigo));
    }

    public List<Pedido> listar() {
        return pedidos.findAllByOrderByCriadoEmDesc();
    }

    public List<Pedido> doCliente(UsuarioLogado usuario) {
        return pedidos.findByClienteIdOrEmailIgnoreCaseOrderByCriadoEmDesc(usuario.id(), usuario.email());
    }

    @Transactional
    public Pedido avancarStatus(String codigo) {
        Pedido pedido = buscar(codigo);
        pedido.avancarStatus();
        return pedido;
    }

    private Map<Produto, Integer> agrupar(List<ItemRequest> itensReq) {
        Map<Produto, Integer> itens = new LinkedHashMap<>();
        for (ItemRequest i : itensReq) {
            Produto p = produtos.buscar(i.productId());
            itens.merge(p, i.qty(), Integer::sum);
        }
        itens.forEach((p, q) -> {
            if (q > 20) throw new RegraNegocioException("Máximo de 20 unidades por produto: " + p.getNome());
        });
        return itens;
    }

    private BigDecimal subtotal(Map<Produto, Integer> itens) {
        return itens.entrySet().stream()
                .map(e -> e.getKey().getPreco().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String novoCodigo() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(CARACTERES.charAt(RANDOM.nextInt(CARACTERES.length())));
            }
            codigo = "EPT-" + Year.now().getValue() + "-" + sb;
        } while (pedidos.existsById(codigo));
        return codigo;
    }
}
