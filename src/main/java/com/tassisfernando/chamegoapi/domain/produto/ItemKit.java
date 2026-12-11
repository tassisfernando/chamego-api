package com.tassisfernando.chamegoapi.domain.produto;

import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;

import java.math.BigDecimal;
import java.util.UUID;

/** Componente de um kit (produto ou insumo), com quantidade por unidade e flag obrigatório. */
public record ItemKit(
        UUID id,
        UUID itemProdutoId,
        UUID itemInsumoId,
        BigDecimal quantidade,
        boolean obrigatorio) {

    public ItemKit {
        boolean temProduto = itemProdutoId != null;
        boolean temInsumo = itemInsumoId != null;
        if (temProduto == temInsumo) {
            throw new RegraDeNegocioViolada("item do kit deve referenciar produto ou insumo (exclusivo)");
        }
        if (quantidade == null || quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraDeNegocioViolada("quantidade do item do kit deve ser positiva");
        }
    }

    public static ItemKit deProduto(UUID produtoId, BigDecimal quantidade, boolean obrigatorio) {
        return new ItemKit(UUID.randomUUID(), produtoId, null, quantidade, obrigatorio);
    }

    public static ItemKit deInsumo(UUID insumoId, BigDecimal quantidade, boolean obrigatorio) {
        return new ItemKit(UUID.randomUUID(), null, insumoId, quantidade, obrigatorio);
    }

    public boolean ehProduto() {
        return itemProdutoId != null;
    }

    public boolean ehInsumo() {
        return itemInsumoId != null;
    }
}