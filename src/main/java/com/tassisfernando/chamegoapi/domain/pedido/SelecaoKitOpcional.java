package com.tassisfernando.chamegoapi.domain.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;

import java.util.UUID;

/** Item opcional de kit selecionado em uma linha de pedido. */
public record SelecaoKitOpcional(UUID itemProdutoId, UUID itemInsumoId) {

    public SelecaoKitOpcional {
        boolean temProduto = itemProdutoId != null;
        boolean temInsumo = itemInsumoId != null;
        if (temProduto == temInsumo) {
            throw new RegraDeNegocioViolada("seleção opcional do kit deve referenciar produto ou insumo");
        }
    }

    public static SelecaoKitOpcional produto(UUID produtoId) {
        return new SelecaoKitOpcional(produtoId, null);
    }

    public static SelecaoKitOpcional insumo(UUID insumoId) {
        return new SelecaoKitOpcional(null, insumoId);
    }
}