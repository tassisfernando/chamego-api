package com.tassisfernando.chamegoapi.application.cliente;

import com.tassisfernando.chamegoapi.domain.cliente.Cliente;
import com.tassisfernando.chamegoapi.domain.cliente.ClienteRepository;
import com.tassisfernando.chamegoapi.domain.compartilhado.Dinheiro;
import com.tassisfernando.chamegoapi.domain.compartilhado.PeriodoOperacao;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RankearClientesUseCase {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    public RankearClientesUseCase(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteRankingResumo> executar(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate inicio = PeriodoOperacao.inicioEfetivo(dataInicio);
        LocalDate fim = PeriodoOperacao.fimEfetivo(dataFim);
        if (fim.isBefore(inicio)) {
            return List.of();
        }

        Map<UUID, Acumulado> porCliente = new HashMap<>();
        for (Pedido pedido : pedidoRepository.listarPorPeriodo(inicio, fim)) {
            if (pedido.status() != StatusPedido.CONFIRMADO) {
                continue;
            }
            Acumulado acumulado = porCliente.computeIfAbsent(pedido.clienteId(), id -> new Acumulado());
            acumulado.totalPedidos++;
            acumulado.valorTotal = acumulado.valorTotal.somar(pedido.valorTotal());
            if (acumulado.dataUltimoPedido == null || pedido.dataPedido().isAfter(acumulado.dataUltimoPedido)) {
                acumulado.dataUltimoPedido = pedido.dataPedido();
            }
        }

        List<Map.Entry<UUID, Acumulado>> ordenados = new ArrayList<>(porCliente.entrySet());
        ordenados.sort(Comparator
                .<Map.Entry<UUID, Acumulado>>comparingLong(e -> e.getValue().totalPedidos)
                .reversed()
                .thenComparing(
                        e -> e.getValue().valorTotal.valor(),
                        Comparator.reverseOrder()));

        List<ClienteRankingResumo> ranking = new ArrayList<>();
        int posicao = 1;
        for (Map.Entry<UUID, Acumulado> entry : ordenados) {
            UUID clienteId = entry.getKey();
            Acumulado acumulado = entry.getValue();
            Cliente cliente = clienteRepository.buscarPorId(clienteId).orElse(null);
            BigDecimal ticketMedio = acumulado.totalPedidos == 0
                    ? BigDecimal.ZERO.setScale(2)
                    : acumulado.valorTotal
                            .valor()
                            .divide(BigDecimal.valueOf(acumulado.totalPedidos), 2, RoundingMode.HALF_UP);
            ranking.add(new ClienteRankingResumo(
                    posicao++,
                    clienteId,
                    cliente == null ? "Cliente" : cliente.nome(),
                    cliente == null ? null : cliente.telefone(),
                    acumulado.totalPedidos,
                    acumulado.valorTotal.valor(),
                    ticketMedio,
                    acumulado.dataUltimoPedido));
        }
        return List.copyOf(ranking);
    }

    private static final class Acumulado {
        long totalPedidos;
        Dinheiro valorTotal = Dinheiro.zero();
        LocalDate dataUltimoPedido;
    }
}