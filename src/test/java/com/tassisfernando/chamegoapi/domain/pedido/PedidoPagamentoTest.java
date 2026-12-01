package com.tassisfernando.chamegoapi.domain.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.brl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PedidoPagamentoTest {

    @Test
    void deveCalcularEntradaERestante() {
        Pedido pedido = pedidoComTotal("100.00");
        pedido.definirPagamento(
                FormaPagamento.PIX,
                CondicaoPagamento.ENTRADA_E_RESTANTE,
                new BigDecimal("40.00"),
                LocalDate.of(2026, 12, 10),
                1);

        assertEquals(StatusPagamento.PARCIAL, pedido.statusPagamento());
        assertEquals(brl("40.00"), pedido.valorEntrada());
        assertEquals(brl("60.00"), pedido.valorRestante());
    }

    @Test
    void deveMarcarAVistaComoPago() {
        Pedido pedido = pedidoComTotal("50.00");
        pedido.definirPagamento(FormaPagamento.DINHEIRO, CondicaoPagamento.A_VISTA, null, null, 1);

        assertEquals(StatusPagamento.PAGO, pedido.statusPagamento());
        assertEquals(brl("50.00"), pedido.valorEntrada());
    }

    @Test
    void deveRecusarEntradaMaiorQueTotal() {
        Pedido pedido = pedidoComTotal("30.00");

        assertThrows(
                RegraDeNegocioViolada.class,
                () -> pedido.definirPagamento(
                        FormaPagamento.PIX,
                        CondicaoPagamento.ENTRADA_E_RESTANTE,
                        new BigDecimal("50.00"),
                        null,
                        1));
    }

    private static Pedido pedidoComTotal(String total) {
        Pedido pedido = Pedido.novo(UUID.randomUUID(), LocalDate.now(), NaturezaPedido.VENDA, null);
        pedido.adicionarItem(new ItemPedido(UUID.randomUUID(), 1, brl(total), brl("10.00")));
        pedido.confirmar();
        return pedido;
    }
}