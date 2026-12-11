package com.tassisfernando.chamegoapi.infrastructure.web.pedido;

import com.tassisfernando.chamegoapi.application.pedido.ItemPedidoComando;
import com.tassisfernando.chamegoapi.domain.pedido.CondicaoPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.FormaPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RegistrarPedidoRequisicao(
        @NotNull UUID clienteId,
        LocalDate dataPedido,
        NaturezaPedido natureza,
        String observacao,
        @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal descontoPercentual,
        Boolean confirmarVenda,
        LocalDate dataEntrega,
        FormaPagamento formaPagamento,
        CondicaoPagamento condicaoPagamento,
        BigDecimal valorEntrada,
        LocalDate dataPagamentoRestante,
        Integer numeroParcelas,
        Boolean vendaPaga,
        LocalDate dataPagamento,
        @NotEmpty @Valid List<ItemRequisicao> itens) {

    public boolean confirmarVendaEfetivo() {
        return confirmarVenda == null || confirmarVenda;
    }

    public record ItemRequisicao(
            @NotNull UUID produtoId,
            int quantidade,
            BigDecimal precoUnitario,
            @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal descontoPercentual,
            List<OpcionalKitRequisicao> opcionaisKit) {

        public ItemPedidoComando paraComando() {
            List<ItemPedidoComando.SelecaoKitOpcionalComando> opcionais = opcionaisKit == null
                    ? List.of()
                    : opcionaisKit.stream()
                            .map(o -> new ItemPedidoComando.SelecaoKitOpcionalComando(
                                    o.itemProdutoId(), o.itemInsumoId()))
                            .toList();
            return new ItemPedidoComando(produtoId, quantidade, precoUnitario, descontoPercentual, opcionais);
        }
    }

    public record OpcionalKitRequisicao(UUID itemProdutoId, UUID itemInsumoId) {}
}