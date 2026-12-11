package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.pedido.CondicaoPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.FormaPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AtualizarPedidoComando(
        UUID id,
        UUID clienteId,
        LocalDate dataPedido,
        NaturezaPedido natureza,
        StatusPedido status,
        String observacao,
        BigDecimal descontoPercentual,
        List<ItemPedidoComando> itens,
        LocalDate dataEntrega,
        FormaPagamento formaPagamento,
        CondicaoPagamento condicaoPagamento,
        BigDecimal valorEntrada,
        LocalDate dataPagamentoRestante,
        Integer numeroParcelas,
        Boolean vendaPaga,
        LocalDate dataPagamento) {

    public AtualizarPedidoComando(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            StatusPedido status,
            String observacao,
            java.math.BigDecimal descontoPercentual,
            List<ItemPedidoComando> itens) {
        this(
                id,
                clienteId,
                dataPedido,
                natureza,
                status,
                observacao,
                descontoPercentual,
                itens,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public AtualizarPedidoComando(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            StatusPedido status,
            String observacao,
            BigDecimal descontoPercentual,
            List<ItemPedidoComando> itens,
            LocalDate dataEntrega,
            FormaPagamento formaPagamento,
            CondicaoPagamento condicaoPagamento,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        this(
                id,
                clienteId,
                dataPedido,
                natureza,
                status,
                observacao,
                descontoPercentual,
                itens,
                dataEntrega,
                formaPagamento,
                condicaoPagamento,
                valorEntrada,
                dataPagamentoRestante,
                numeroParcelas,
                null,
                null);
    }

    public DadosPagamentoComando dadosPagamento() {
        return new DadosPagamentoComando(
                formaPagamento, condicaoPagamento, valorEntrada, dataPagamentoRestante, numeroParcelas);
    }
}
