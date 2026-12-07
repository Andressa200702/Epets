package com.site.epets.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.site.epets.model.*;
import com.site.epets.validation.Cpf;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public final class Dtos {
    private Dtos() {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ProdutoResponse(String id, String name, String brand, String pet, String category, String fase,
                                  String detail, String description, BigDecimal price, BigDecimal cost,
                                  int stock, int minStock, String image, boolean featured) {
        public static ProdutoResponse publico(Produto p) {
            return de(p, false);
        }

        public static ProdutoResponse completo(Produto p) {
            return de(p, true);
        }

        private static ProdutoResponse de(Produto p, boolean comCusto) {
            return new ProdutoResponse(p.getId(), p.getNome(), p.getMarca(), p.getEspecie(), p.getCategoria(),
                    p.getFase(), p.getDetalhe(), p.getDescricao(), p.getPreco(), comCusto ? p.getCusto() : null,
                    p.getEstoque(), p.getEstoqueMinimo(), p.getImagem(), p.isDestaque());
        }
    }

    public record ProdutoRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 120, message = "Nome muito longo.") String name,
            @Size(max = 60, message = "Marca muito longa.") String brand,
            @NotBlank(message = "Informe o pet.") @Size(max = 40) String pet,
            @NotBlank(message = "Informe a categoria.") @Size(max = 40) String category,
            @Size(max = 20) String fase,
            @Size(max = 120, message = "Detalhe muito longo.") String detail,
            @Size(max = 500, message = "Descrição muito longa (máx. 500).") String description,
            @NotNull(message = "Informe o preço.") @DecimalMin(value = "0.0", message = "O preço não pode ser negativo.") BigDecimal price,
            @DecimalMin(value = "0.0", message = "O custo não pode ser negativo.") BigDecimal cost,
            @Min(value = 0, message = "O estoque não pode ser negativo.") Integer stock,
            @Min(value = 0, message = "O estoque mínimo não pode ser negativo.") Integer minStock,
            @Size(max = 200) String image,
            Boolean featured) {
    }

    public record MovimentacaoResponse(String id, LocalDateTime date, String productId, String productName,
                                       TipoMovimentacao type, int quantity, String reason) {
        public static MovimentacaoResponse de(Movimentacao m) {
            return new MovimentacaoResponse(String.valueOf(m.getId()), m.getCriadoEm(), m.getProduto().getId(),
                    m.getProduto().getNome(), m.getTipo(), m.getQuantidade(), m.getMotivo());
        }
    }

    public record MovimentacaoRequest(
            @NotBlank(message = "Escolha o produto.") String productId,
            @NotNull(message = "Escolha o tipo: Entrada, Saída ou Ajuste.") TipoMovimentacao type,
            @NotNull(message = "Informe a quantidade.") @Min(value = 0, message = "A quantidade não pode ser negativa.") Integer quantity,
            @Size(max = 200, message = "Motivo muito longo.") String reason) {
    }

    public record ItemRequest(
            @NotBlank(message = "Informe o produto.") @JsonAlias("produtoId") String productId,
            @Min(value = 1, message = "A quantidade mínima é 1.") @Max(value = 20, message = "Máximo de 20 unidades por produto.")
            @JsonAlias("quantidade") int qty) {
    }

    public record ResumoRequest(@NotEmpty(message = "A sacola está vazia.") @Valid @JsonAlias("itens") List<ItemRequest> items,
                                String cupom,
                                @JsonAlias("modoEntrega") ModoEntrega entrega) {
    }

    public record ResumoResponse(int unidades, BigDecimal subtotal, BigDecimal desconto,
                                 BigDecimal frete, BigDecimal total, String cupomAplicado) {
    }

    public record FreteResponse(String cep, boolean entregaLocal, BigDecimal valor,
                                String prazo, String mensagem) {
    }

    public record CupomRequest(@NotBlank(message = "Digite o código do cupom.") String codigo,
                               @NotNull(message = "Informe o subtotal.") @DecimalMin("0.0") BigDecimal subtotal) {
    }

    public record CupomResponse(boolean valido, String codigo, BigDecimal desconto, String mensagem) {
    }

    public record ClienteDados(
            @NotBlank(message = "Informe o nome.") @Size(min = 3, max = 120, message = "O nome precisa ter de 3 a 120 letras.") String nome,
            @NotBlank(message = "Informe o CPF.") @Cpf String cpf,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 120) String email,
            @NotBlank(message = "Informe o telefone.")
            @Pattern(regexp = "\\(?\\d{2}\\)? ?\\d{4,5}-?\\d{4}", message = "Telefone inválido, use (11) 90000-0000.")
            @JsonAlias("celular") String telefone) {
    }

    public record Endereco(
            @NotBlank(message = "Informe o CEP.") @Pattern(regexp = "\\d{5}-?\\d{3}", message = "O CEP precisa ter 8 números.") String cep,
            @NotBlank(message = "Informe a rua.") @Size(max = 150) String rua,
            @NotBlank(message = "Informe o número.") @Size(max = 10) String numero,
            @Size(max = 80) String complemento,
            @NotBlank(message = "Informe o bairro.") @Size(max = 80) String bairro,
            @NotBlank(message = "Informe a cidade.") @Size(max = 80) String cidade) {
    }

    public record PedidoRequest(
            @NotNull(message = "Informe os dados de quem compra.") @Valid ClienteDados customer,
            @NotNull(message = "Escolha entrega ou retirada.") ModoEntrega entrega,
            @Valid Endereco endereco,
            @NotNull(message = "Escolha a forma de pagamento.") FormaPagamento pagamento,
            @Min(value = 1, message = "Mínimo de 1 parcela.") @Max(value = 6, message = "Máximo de 6 parcelas.") Integer parcelas,
            @Pattern(regexp = "\\d{4}", message = "Envie só os 4 últimos números do cartão.") String cartaoFinal,
            @Size(max = 30) String cupom,
            @DecimalMin(value = "0.0", message = "Valor para troco inválido.") BigDecimal trocoPara,
            @NotEmpty(message = "A sacola está vazia.") @Valid List<ItemRequest> items) {
    }

    public record ItemPedidoResponse(String productId, String name, String detail, String image,
                                     BigDecimal price, int qty, BigDecimal subtotal) {
        public static ItemPedidoResponse de(ItemPedido i) {
            Produto p = i.getProduto();
            return new ItemPedidoResponse(p.getId(), p.getNome(), p.getDetalhe(), p.getImagem(),
                    i.getPrecoUnitario(), i.getQuantidade(), i.getSubtotal());
        }
    }

    public record ClienteResponse(String nome, String cpf, String email, String telefone) {
    }

    public record EtapaResponse(String etapa, boolean concluida, boolean atual) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PedidoResponse(String id, LocalDateTime date, ClienteResponse customer, ModoEntrega entrega,
                                 Endereco endereco, FormaPagamento pagamento, List<ItemPedidoResponse> items,
                                 BigDecimal subtotal, BigDecimal frete, BigDecimal desconto, String cupom,
                                 int parcelas, BigDecimal valorParcela, String cartaoFinal, String userId,
                                 BigDecimal total, BigDecimal trocoPara, BigDecimal troco,
                                 StatusPedido status, String statusDescricao, List<EtapaResponse> etapas) {
        public static PedidoResponse de(Pedido p) {
            List<EtapaResponse> etapas = Arrays.stream(StatusPedido.values())
                    .map(s -> new EtapaResponse(etapa(s, p.getModoEntrega()),
                            s.ordinal() <= p.getStatus().ordinal(),
                            s == p.getStatus()))
                    .toList();
            BigDecimal valorParcela = p.getTotal().divide(BigDecimal.valueOf(p.getParcelas()), 2, RoundingMode.HALF_UP);
            Endereco endereco = p.getModoEntrega() == ModoEntrega.ENTREGA
                    ? new Endereco(p.getCep(), p.getRua(), p.getNumero(), p.getComplemento(), p.getBairro(), p.getCidade())
                    : null;
            String userId = p.getCliente() != null ? String.valueOf(p.getCliente().getId()) : null;
            return new PedidoResponse(p.getCodigo(), p.getCriadoEm(),
                    new ClienteResponse(p.getNome(), p.getCpf(), p.getEmail(), p.getCelular()),
                    p.getModoEntrega(), endereco, p.getFormaPagamento(),
                    p.getItens().stream().map(ItemPedidoResponse::de).toList(),
                    p.getSubtotal(), p.getFrete(), p.getDesconto(), p.getCupom(),
                    p.getParcelas(), valorParcela, p.getCartaoFinal(), userId, p.getTotal(),
                    p.getTrocoPara(), p.getTroco(), p.getStatus(),
                    etapa(p.getStatus(), p.getModoEntrega()), etapas);
        }

        private static String etapa(StatusPedido s, ModoEntrega modo) {
            if (s == StatusPedido.SAIU_PARA_ENTREGA && modo == ModoEntrega.RETIRADA) return "Pronto para retirada";
            if (s == StatusPedido.ENTREGUE && modo == ModoEntrega.RETIRADA) return "Retirado";
            return s.getDescricao();
        }
    }

    public record ContatoRequest(@NotBlank(message = "Informe o nome do pet.") @Size(max = 80) String nomePet,
                                 @NotBlank(message = "Informe a espécie.") @Size(max = 40) String especie,
                                 @Size(max = 1000, message = "Mensagem muito longa (máx. 1000).") String mensagem) {
    }

    public record ContatoResponse(Long id, String nomePet, String especie, String mensagem,
                                  LocalDateTime recebidaEm, String resposta) {
        public static ContatoResponse de(MensagemContato m) {
            return new ContatoResponse(m.getId(), m.getNomePet(), m.getEspecie(), m.getMensagem(),
                    m.getRecebidaEm(), "Recebemos a sua mensagem sobre " + m.getNomePet() + "!");
        }
    }

    public record ErroResponse(int status, String erro, List<String> detalhes) {
    }
}
