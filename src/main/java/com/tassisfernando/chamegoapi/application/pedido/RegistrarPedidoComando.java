package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.pedido.CondicaoPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.FormaPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RegistrarPedidoComando(
        UUID clienteId,
        LocalDate dataPedido,
        NaturezaPedido natureza,
        String observacao,
        BigDecimal descontoPercentual,
        boolean confirmarVenda,
        List<ItemPedidoComando> itens,
        LocalDate dataEntrega,
        FormaPagamento formaPagamento,
        CondicaoPagamento condicaoPagamento,
        BigDecimal valorEntrada,
        LocalDate dataPagamentoRestante,
        Integer numeroParcelas,
        Boolean vendaPaga,
        LocalDate dataPagamento) {

    public RegistrarPedidoComando(
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            String observacao,
            BigDecimal descontoPercentual,
            boolean confirmarVenda,
            List<ItemPedidoComando> itens) {
        this(
                clienteId,
                dataPedido,
                natureza,
                observacao,
                descontoPercentual,
                confirmarVenda,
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

    public RegistrarPedidoComando(
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            String observacao,
            BigDecimal descontoPercentual,
            boolean confirmarVenda,
            List<ItemPedidoComando> itens,
            LocalDate dataEntrega) {
        this(
                clienteId,
                dataPedido,
                natureza,
                observacao,
                descontoPercentual,
                confirmarVenda,
                itens,
                dataEntrega,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public RegistrarPedidoComando(
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            String observacao,
            BigDecimal descontoPercentual,
            boolean confirmarVenda,
            List<ItemPedidoComando> itens,
            LocalDate dataEntrega,
            FormaPagamento formaPagamento,
            CondicaoPagamento condicaoPagamento,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        this(
                clienteId,
                dataPedido,
                natureza,
                observacao,
                descontoPercentual,
                confirmarVenda,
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