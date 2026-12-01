package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.pedido.CondicaoPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosPagamentoComando(
        FormaPagamento formaPagamento,
        CondicaoPagamento condicaoPagamento,
        BigDecimal valorEntrada,
        LocalDate dataPagamentoRestante,
        Integer numeroParcelas) {

    public static DadosPagamentoComando vazio() {
        return new DadosPagamentoComando(null, null, null, null, null);
    }

    public boolean informado() {
        return formaPagamento != null
                || condicaoPagamento != null
                || valorEntrada != null
                || dataPagamentoRestante != null
                || numeroParcelas != null;
    }
}