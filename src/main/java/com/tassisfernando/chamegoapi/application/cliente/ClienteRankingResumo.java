package com.tassisfernando.chamegoapi.application.cliente;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ClienteRankingResumo(
        int posicao,
        UUID clienteId,
        String nome,
        String telefone,
        long totalPedidos,
        BigDecimal valorTotalGasto,
        BigDecimal ticketMedio,
        LocalDate dataUltimoPedido) {}
