package com.tassisfernando.chamegoapi.application.pedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ItemPedidoComando(
        UUID produtoId,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal descontoPercentual,
        List<SelecaoKitOpcionalComando> opcionaisKit) {

    public ItemPedidoComando(UUID produtoId, int quantidade, BigDecimal precoUnitario) {
        this(produtoId, quantidade, precoUnitario, null, List.of());
    }

    public ItemPedidoComando(
            UUID produtoId, int quantidade, BigDecimal precoUnitario, BigDecimal descontoPercentual) {
        this(produtoId, quantidade, precoUnitario, descontoPercentual, List.of());
    }

    public record SelecaoKitOpcionalComando(UUID itemProdutoId, UUID itemInsumoId) {}
}