package com.tassisfernando.chamegoapi.domain.produto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Calcula quantos kits podem ser montados com base no estoque dos itens obrigatórios.
 * Itens opcionais não reduzem a disponibilidade base.
 */
public final class KitDisponibilidade {

    private KitDisponibilidade() {}

    public record Resultado(int quantidadeDisponivel, UUID gargaloProdutoId, UUID gargaloInsumoId) {
        public static Resultado semComposicao() {
            return new Resultado(0, null, null);
        }
    }

    public static Resultado calcular(
            List<ItemKit> itensKit,
            Function<UUID, BigDecimal> estoqueProduto,
            Function<UUID, BigDecimal> estoqueInsumo) {
        List<ItemKit> obrigatorios = itensKit == null
                ? List.of()
                : itensKit.stream().filter(ItemKit::obrigatorio).toList();
        if (obrigatorios.isEmpty()) {
            return Resultado.semComposicao();
        }

        int minimo = Integer.MAX_VALUE;
        UUID gargaloProduto = null;
        UUID gargaloInsumo = null;
        for (ItemKit item : obrigatorios) {
            BigDecimal estoque = item.ehProduto()
                    ? valorOuZero(estoqueProduto.apply(item.itemProdutoId()))
                    : valorOuZero(estoqueInsumo.apply(item.itemInsumoId()));
            int maxDoItem = estoque
                    .divide(item.quantidade(), 0, RoundingMode.FLOOR)
                    .intValue();
            if (maxDoItem < minimo) {
                minimo = maxDoItem;
                gargaloProduto = item.ehProduto() ? item.itemProdutoId() : null;
                gargaloInsumo = item.ehInsumo() ? item.itemInsumoId() : null;
            }
        }
        return new Resultado(minimo == Integer.MAX_VALUE ? 0 : Math.max(0, minimo), gargaloProduto, gargaloInsumo);
    }

    public static Resultado calcular(
            List<ItemKit> itensKit,
            Map<UUID, BigDecimal> estoquesProduto,
            Map<UUID, BigDecimal> estoquesInsumo) {
        return calcular(
                itensKit,
                id -> estoquesProduto.getOrDefault(id, BigDecimal.ZERO),
                id -> estoquesInsumo.getOrDefault(id, BigDecimal.ZERO));
    }

    private static BigDecimal valorOuZero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}