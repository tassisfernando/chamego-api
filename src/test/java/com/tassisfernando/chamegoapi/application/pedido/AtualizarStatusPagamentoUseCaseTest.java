package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarStatusPagamentoUseCaseTest {

    @Mock
    private PedidoRepository pedidoRepository;

    private AtualizarStatusPagamentoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AtualizarStatusPagamentoUseCase(pedidoRepository);
    }

    @Test
    void deveMarcarPedidoComoPago() {
        Pedido pedido = Pedido.reconstituir(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDate.now(),
                StatusPedido.CONFIRMADO,
                NaturezaPedido.VENDA,
                null,
                null,
                List.of(new ItemPedido(UUID.randomUUID(), 1, brl("50.00"), brl("10.00"))));
        when(pedidoRepository.buscarPorId(pedido.id())).thenReturn(Optional.of(pedido));
        when(pedidoRepository.salvar(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido resultado = useCase.executar(pedido.id(), StatusPagamento.PAGO, LocalDate.of(2026, 3, 1));

        assertTrue(resultado.estaPago());
        assertEquals(StatusPagamento.PAGO, resultado.statusPagamento());
        assertEquals(LocalDate.of(2026, 3, 1), resultado.dataPagamento());
        assertEquals(brl("0.00"), resultado.valorRestante());
    }
}