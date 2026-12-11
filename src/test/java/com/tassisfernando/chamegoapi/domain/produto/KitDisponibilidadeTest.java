package com.tassisfernando.chamegoapi.domain.produto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class KitDisponibilidadeTest {

    @Test
    void calculaGargaloPelosObrigatoriosEIgnoraOpcionais() {
        UUID vela = UUID.randomUUID();
        UUID sabonete = UUID.randomUUID();
        UUID caixa = UUID.randomUUID();

        List<ItemKit> itens = List.of(
                ItemKit.deProduto(vela, new BigDecimal("2"), true),
                ItemKit.deInsumo(sabonete, new BigDecimal("1"), true),
                ItemKit.deInsumo(caixa, new BigDecimal("1"), false));

        KitDisponibilidade.Resultado resultado = KitDisponibilidade.calcular(
                itens,
                Map.of(vela, new BigDecimal("10")),
                Map.of(sabonete, new BigDecimal("3"), caixa, BigDecimal.ZERO));

        assertEquals(3, resultado.quantidadeDisponivel());
        assertEquals(sabonete, resultado.gargaloInsumoId());
        assertNull(resultado.gargaloProdutoId());
    }
}