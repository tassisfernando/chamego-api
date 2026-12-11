package com.tassisfernando.chamegoapi.application.cliente;

import com.tassisfernando.chamegoapi.domain.cliente.Cliente;
import com.tassisfernando.chamegoapi.domain.cliente.ClienteRepository;
import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.brl;
import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.cliente;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankearClientesUseCaseTest {

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private ClienteRepository clienteRepository;

    private RankearClientesUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RankearClientesUseCase(pedidoRepository, clienteRepository);
    }

    @Test
    void ordenaPorTotalPedidosEDepoisPorValor() {
        Cliente a = cliente("Ana");
        Cliente b = cliente("Bia");
        when(clienteRepository.buscarPorId(a.id())).thenReturn(Optional.of(a));
        when(clienteRepository.buscarPorId(b.id())).thenReturn(Optional.of(b));
        when(pedidoRepository.listarPorPeriodo(any(), any())).thenReturn(List.of(
                pedidoConfirmado(a.id(), "40.00", LocalDate.of(2026, 1, 10)),
                pedidoConfirmado(a.id(), "20.00", LocalDate.of(2026, 1, 12)),
                pedidoConfirmado(b.id(), "100.00", LocalDate.of(2026, 1, 11)),
                Pedido.reconstituir(
                        UUID.randomUUID(),
                        a.id(),
                        LocalDate.of(2026, 1, 5),
                        StatusPedido.ORCAMENTO,
                        NaturezaPedido.VENDA,
                        null,
                        null,
                        List.of(new ItemPedido(UUID.randomUUID(), 1, brl("99.00"), brl("10.00"))))));

        List<ClienteRankingResumo> ranking =
                useCase.executar(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertEquals(2, ranking.size());
        assertEquals(a.id(), ranking.getFirst().clienteId());
        assertEquals(2, ranking.getFirst().totalPedidos());
        assertEquals(b.id(), ranking.get(1).clienteId());
        assertEquals(1, ranking.get(1).totalPedidos());
    }

    private static Pedido pedidoConfirmado(UUID clienteId, String total, LocalDate data) {
        Pedido pedido = Pedido.reconstituir(
                UUID.randomUUID(),
                clienteId,
                data,
                StatusPedido.CONFIRMADO,
                NaturezaPedido.VENDA,
                null,
                null,
                List.of(new ItemPedido(UUID.randomUUID(), 1, brl(total), brl("5.00"))));
        return pedido;
    }
}